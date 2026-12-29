package org.triplea.ai.benchmark.runner;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import javax.annotation.Nullable;
import org.snakeyaml.engine.v2.api.Load;
import org.snakeyaml.engine.v2.api.LoadSettings;

/**
 * Reads a kata folder's {@code kata.yaml}. Unknown keys and unknown AI or metric names are errors,
 * so a typo fails the run instead of silently using a default.
 */
public final class KataParser {
  public static final String DESCRIPTOR = "kata.yaml";

  private static final Set<String> TOP_KEYS =
      Set.of(
          "name",
          "description",
          "start",
          "seats",
          "reference_ai",
          "limits",
          "primary_metric",
          "metrics",
          "props",
          "detail",
          "bid",
          "scripts",
          "goal");
  private static final Set<String> START_KEYS = Set.of("map", "save", "human", "position");
  private static final String PLACE = "place";
  private static final String ATTACKED = "attacked";
  private static final String TUV_SWING = "tuv_swing";
  private static final String MAX_LOST = "max_lost";
  private static final Set<String> POSITION_KEYS =
      Set.of("round", "player", "clear", "pus", "territories");
  private static final Set<String> TERRITORY_KEYS = Set.of("owner", "units", "cargo");
  private static final Set<String> SCRIPT_KEYS = Set.of("player", "round", "file");
  private static final Set<String> LIMIT_KEYS =
      Set.of(
          "rounds",
          "thorough_rounds",
          "min_games",
          "max_games",
          "game_timeout_minutes",
          "stop_after");

  private final Collection<String> knownAis;
  private final List<String> knownMetrics;
  private final boolean thorough;
  private final String answer;

  /** {@code knownMetrics} is in registry order, which is the default metric order. */
  public KataParser(final Collection<String> knownAis, final List<String> knownMetrics) {
    this(knownAis, knownMetrics, false, "");
  }

  /**
   * A thorough parser resolves each kata's round cap to its {@code thorough_rounds}. With an {@code
   * answer}, the player whose turn a hand-made position starts at plays that turn from the script
   * {@code <answer>.json} in the kata folder.
   */
  public KataParser(
      final Collection<String> knownAis,
      final List<String> knownMetrics,
      final boolean thorough,
      final String answer) {
    this.knownAis = knownAis;
    this.knownMetrics = knownMetrics;
    this.thorough = thorough;
    this.answer = answer;
  }

  public Kata parse(final Path kataDir) {
    final Path file = kataDir.resolve(DESCRIPTOR);
    try {
      return parse(kataDir, Files.readString(file));
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    } catch (final IllegalArgumentException e) {
      throw new IllegalArgumentException(file + ": " + e.getMessage(), e);
    }
  }

  Kata parse(final Path kataDir, final String yaml) {
    final Map<String, Object> root =
        asMap(new Load(LoadSettings.builder().build()).loadFromString(yaml), "the descriptor");
    requireKnownKeys(root, TOP_KEYS, "top level");
    final Map<String, Object> limits = asMap(require(root, "limits"), "limits");
    requireKnownKeys(limits, LIMIT_KEYS, "limits");
    final int rounds = positiveInt(require(limits, "rounds"), "limits.rounds");
    final int thoroughRounds =
        positiveInt(limits.getOrDefault("thorough_rounds", rounds), "limits.thorough_rounds");
    if (thoroughRounds < rounds) {
      throw new IllegalArgumentException("limits.thorough_rounds is below limits.rounds");
    }
    final Kata.Limits parsedLimits =
        new Kata.Limits(
            thorough ? thoroughRounds : rounds,
            thoroughRounds,
            positiveInt(limits.getOrDefault("min_games", 2), "limits.min_games"),
            positiveInt(limits.getOrDefault("max_games", 20), "limits.max_games"),
            positiveInt(
                limits.getOrDefault("game_timeout_minutes", 30), "limits.game_timeout_minutes"),
            limits.containsKey("stop_after")
                ? string(limits.get("stop_after"), "limits.stop_after")
                : null);
    if (parsedLimits.minGames() > parsedLimits.maxGames()) {
      throw new IllegalArgumentException("limits.min_games is above limits.max_games");
    }
    final List<String> metrics =
        root.containsKey("metrics") ? stringList(root.get("metrics"), "metrics") : knownMetrics;
    metrics.forEach(metric -> requireOneOf(metric, knownMetrics, "metrics"));
    final String primaryMetric =
        string(root.getOrDefault("primary_metric", "tuv"), "primary_metric");
    requireOneOf(primaryMetric, metrics, "primary_metric");
    if (root.containsKey("bid") && asMap(require(root, "start"), "start").containsKey("human")) {
      throw new IllegalArgumentException("a human start already holds its bid; drop bid");
    }
    final Kata.Start start = start(kataDir, asMap(require(root, "start"), "start"));
    final List<String> seats = stringList(require(root, "seats"), "seats");
    if (seats.isEmpty() || Set.copyOf(seats).size() != seats.size()) {
      throw new IllegalArgumentException("seats must be a non-empty list without repeats");
    }
    return new Kata(
        string(root.getOrDefault("name", kataDir.getFileName().toString()), "name"),
        string(root.getOrDefault("description", ""), "description"),
        kataDir,
        start,
        seats,
        ai(root.getOrDefault("reference_ai", AiRegistry.FIXED_REFERENCE), "reference_ai"),
        parsedLimits,
        primaryMetric,
        metrics,
        props(root.getOrDefault("props", Map.of())),
        // Per-step territory state and AI logs default on for focused, stop_after runs.
        bool(root.getOrDefault("detail", parsedLimits.stopAfter() != null), "detail"),
        root.containsKey("bid") ? inside(kataDir, root.get("bid"), "bid") : null,
        withAnswer(kataDir, start, scripts(kataDir, root.getOrDefault("scripts", List.of()))),
        goal(root.getOrDefault("goal", Map.of())),
        goalPlace(asMap(root.getOrDefault("goal", Map.of()), "goal")),
        bool(
            asMap(root.getOrDefault("goal", Map.of()), "goal").getOrDefault(ATTACKED, false),
            "goal.attacked"),
        minTuvSwing(asMap(root.getOrDefault("goal", Map.of()), "goal").get(TUV_SWING)),
        maxLost(asMap(root.getOrDefault("goal", Map.of()), "goal").get(MAX_LOST)));
  }

  private List<Kata.Script> withAnswer(
      final Path kataDir, final Kata.Start start, final List<Kata.Script> scripts) {
    if (answer.isEmpty()) {
      return scripts;
    }
    final Kata.Script turn;
    if (start.position() != null) {
      turn = answerTurn(kataDir, start.position().player(), start.position().round());
    } else if (start.human() != null) {
      turn = answerTurn(kataDir, start.human().player(), start.human().round());
    } else {
      throw new IllegalArgumentException("an answer needs a start.position or start.human");
    }
    final List<Kata.Script> all = new ArrayList<>(scripts);
    all.add(turn);
    return List.copyOf(all);
  }

  private Kata.Script answerTurn(final Path kataDir, final String player, final int round) {
    return new Kata.Script(player, round, inside(kataDir, answer + ".json", "answer"));
  }

  /** Territories by the player who must own them when the game stops. */
  private static Map<String, List<String>> goal(final Object value) {
    final Map<String, List<String>> goal = new TreeMap<>();
    asMap(value, "goal")
        .forEach(
            (player, names) -> {
              if (!Set.of(PLACE, ATTACKED, TUV_SWING, MAX_LOST).contains(player)) {
                goal.put(player, stringList(names, "goal." + player));
              }
            });
    return goal;
  }

  /** Where the battles that {@code tuv_swing} and {@code max_lost} count are, or null: anywhere. */
  @Nullable
  private static String goalPlace(final Map<String, Object> goal) {
    if (!goal.containsKey(PLACE)) {
      return null;
    }
    if (!goal.containsKey(TUV_SWING) && !goal.containsKey(MAX_LOST)) {
      throw new IllegalArgumentException("goal.place goes with tuv_swing or max_lost");
    }
    return string(goal.get(PLACE), "goal.place");
  }

  /** The least a game's {@link Goal#tuvSwing} may be, or null when the goal doesn't ask. */
  @Nullable
  private static Integer minTuvSwing(@Nullable final Object value) {
    if (value == null || value instanceof Integer) {
      return (Integer) value;
    }
    throw new IllegalArgumentException("goal.tuv_swing must be a whole number: " + value);
  }

  /** The most units of each type the seat may lose in battle. */
  private static Map<String, Integer> maxLost(@Nullable final Object value) {
    final Map<String, Integer> most = new TreeMap<>();
    if (value != null) {
      asMap(value, "goal.max_lost")
          .forEach((type, n) -> most.put(type, count(n, "goal.max_lost." + type)));
    }
    return most;
  }

  private static List<Kata.Script> scripts(final Path kataDir, final Object value) {
    if (!(value instanceof List<?> list)) {
      throw new IllegalArgumentException("scripts must be a list");
    }
    final List<Kata.Script> scripts = new ArrayList<>();
    final Set<String> turns = new TreeSet<>();
    for (final Object item : list) {
      final Map<String, Object> entry = asMap(item, "a scripts entry");
      requireKnownKeys(entry, SCRIPT_KEYS, "scripts");
      final Kata.Script script =
          new Kata.Script(
              string(require(entry, "player"), "scripts.player"),
              positiveInt(require(entry, "round"), "scripts.round"),
              inside(kataDir, require(entry, "file"), "scripts.file"));
      if (!turns.add(script.player() + "@" + script.round())) {
        throw new IllegalArgumentException(
            "scripts: two scripts for " + script.player() + " in round " + script.round());
      }
      scripts.add(script);
    }
    return List.copyOf(scripts);
  }

  private static Kata.Start start(final Path kataDir, final Map<String, Object> start) {
    requireKnownKeys(start, START_KEYS, "start");
    final boolean map = start.containsKey("map");
    if (map == start.containsKey("save")) {
      throw new IllegalArgumentException("start needs exactly one of map or save");
    }
    final String key = map ? "map" : "save";
    // Positions on the same map share its file.
    final Path file =
        inside(
            start.containsKey("position") || start.containsKey("human")
                ? kataDir.resolve("../..")
                : kataDir,
            kataDir,
            start.get(key),
            "start." + key);
    if (start.containsKey("position")) {
      if (!map || start.containsKey("human")) {
        throw new IllegalArgumentException("start.position goes with map alone");
      }
      return new Kata.Start(
          Kata.StartKind.MAP, file, null, position(asMap(start.get("position"), "start.position")));
    }
    if (!start.containsKey("human")) {
      return new Kata.Start(map ? Kata.StartKind.MAP : Kata.StartKind.SAVE, file);
    }
    if (!map) {
      throw new IllegalArgumentException(
          "start.human rebuilds a position on a map; use map, not save");
    }
    final String[] spec = string(start.get("human"), "start.human").split("@");
    if (spec.length != 3) {
      throw new IllegalArgumentException("start.human must be <export.jsonl>@<round>@<player>");
    }
    final int round;
    try {
      round = Integer.parseInt(spec[1]);
    } catch (final NumberFormatException e) {
      throw new IllegalArgumentException("start.human round is not a number: " + spec[1], e);
    }
    return new Kata.Start(
        Kata.StartKind.MAP,
        file,
        new Kata.Human(inside(kataDir, spec[0], "start.human"), round, spec[2]),
        null);
  }

  private static Kata.Position position(final Map<String, Object> position) {
    requireKnownKeys(position, POSITION_KEYS, "start.position");
    final JsonObject territories = new JsonObject();
    asMap(position.getOrDefault("territories", Map.of()), "start.position.territories")
        .forEach((name, value) -> territories.add(name, territory(name, asMap(value, name))));
    asMap(position.getOrDefault("pus", Map.of()), "start.position.pus")
        .forEach(
            (player, pus) -> {
              final JsonObject resources = new JsonObject();
              resources.addProperty("res|PUs", count(pus, "pus of " + player));
              final JsonObject entry = new JsonObject();
              entry.add("u", resources);
              territories.add("@" + player, entry);
            });
    return new Kata.Position(
        positiveInt(position.getOrDefault("round", 1), "start.position.round"),
        string(require(position, "player"), "start.position.player"),
        bool(position.getOrDefault("clear", false), "start.position.clear"),
        territories);
  }

  /** A territory as the forum-save export writes it, see {@link StartPosition}. */
  private static JsonObject territory(final String name, final Map<String, Object> value) {
    requireKnownKeys(value, TERRITORY_KEYS, name);
    final JsonObject entry = new JsonObject();
    if (value.containsKey("owner")) {
      entry.addProperty("o", string(value.get("owner"), name + " owner"));
    }
    final JsonObject units = new JsonObject();
    asMap(value.getOrDefault("units", Map.of()), name + " units")
        .forEach((player, types) -> addUnits(units, player, types, name));
    entry.add("u", units);
    final JsonArray cargo = new JsonArray();
    asMap(value.getOrDefault("cargo", Map.of()), name + " cargo")
        .forEach(
            (player, loads) -> {
              if (!(loads instanceof List<?> list)) {
                throw new IllegalArgumentException(name + " cargo must list each transport's load");
              }
              for (final Object load : list) {
                final JsonObject loaded = new JsonObject();
                addUnits(loaded, player, load, name);
                final JsonObject transport = new JsonObject();
                transport.addProperty("by", player + "|transport");
                transport.add("u", loaded);
                cargo.add(transport);
              }
            });
    if (!cargo.isEmpty()) {
      entry.add("cargo", cargo);
    }
    return entry;
  }

  private static void addUnits(
      final JsonObject units, final String player, final Object types, final String territory) {
    asMap(types, territory + " units of " + player)
        .forEach(
            (type, n) ->
                units.addProperty(
                    player + "|" + type, count(n, territory + " " + player + " " + type)));
  }

  /** A path named in the descriptor, which must stay inside the kata folder. */
  private static Path inside(final Path kataDir, final Object value, final String key) {
    return inside(kataDir, kataDir, value, key);
  }

  private static Path inside(
      final Path root, final Path kataDir, final Object value, final String key) {
    final Path file = kataDir.resolve(string(value, key)).normalize();
    if (!file.startsWith(root.normalize())) {
      throw new IllegalArgumentException(
          key + " must be inside " + (root.equals(kataDir) ? "the kata folder" : "this repo"));
    }
    return file;
  }

  private String ai(final Object value, final String key) {
    final String name = string(value, key);
    requireOneOf(name, knownAis, key);
    return name;
  }

  private static boolean bool(final Object value, final String key) {
    if (!(value instanceof Boolean b)) {
      throw new IllegalArgumentException(key + " must be true or false");
    }
    return b;
  }

  private static Map<String, String> props(final Object value) {
    final Map<String, String> props = new TreeMap<>();
    asMap(value, "props").forEach((name, v) -> props.put(name, String.valueOf(v)));
    return props;
  }

  private static Object require(final Map<String, Object> map, final String key) {
    final Object value = map.get(key);
    if (value == null) {
      throw new IllegalArgumentException("missing required key '" + key + "'");
    }
    return value;
  }

  private static void requireKnownKeys(
      final Map<String, Object> map, final Set<String> known, final String where) {
    final Set<String> unknown = new TreeSet<>(map.keySet());
    unknown.removeAll(known);
    if (!unknown.isEmpty()) {
      throw new IllegalArgumentException(
          "unknown key(s) " + unknown + " in " + where + "; allowed: " + new TreeSet<>(known));
    }
  }

  private static void requireOneOf(
      final String value, final Collection<String> allowed, final String key) {
    if (!allowed.contains(value)) {
      throw new IllegalArgumentException(key + ": unknown '" + value + "'; known: " + allowed);
    }
  }

  private static Map<String, Object> asMap(final Object value, final String what) {
    if (!(value instanceof Map<?, ?> map)) {
      throw new IllegalArgumentException(what + " must be a mapping");
    }
    final Map<String, Object> result = new LinkedHashMap<>();
    map.forEach((k, v) -> result.put(String.valueOf(k), v));
    return result;
  }

  private static String string(final Object value, final String key) {
    if (!(value instanceof String s) || s.isBlank() && !key.equals("description")) {
      throw new IllegalArgumentException(key + " must be a non-empty string");
    }
    return s;
  }

  private static List<String> stringList(final Object value, final String key) {
    if (!(value instanceof List<?> list)) {
      throw new IllegalArgumentException(key + " must be a list");
    }
    final List<String> result = new ArrayList<>();
    list.forEach(item -> result.add(string(item, key)));
    return List.copyOf(result);
  }

  private static int count(final Object value, final String key) {
    if (!(value instanceof Integer i) || i < 0) {
      throw new IllegalArgumentException(key + " must be a number, 0 or more");
    }
    return i;
  }

  private static int positiveInt(final Object value, final String key) {
    if (!(value instanceof Integer i) || i <= 0) {
      throw new IllegalArgumentException(key + " must be a positive integer");
    }
    return i;
  }
}
