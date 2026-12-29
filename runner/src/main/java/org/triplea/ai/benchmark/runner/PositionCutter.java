package org.triplea.ai.benchmark.runner;

import com.google.gson.JsonObject;
import games.strategy.engine.data.GameData;
import games.strategy.engine.data.GameMap;
import games.strategy.engine.data.GamePlayer;
import games.strategy.engine.data.Territory;
import games.strategy.engine.data.Unit;
import games.strategy.engine.data.gameparser.GameParser;
import games.strategy.engine.framework.GameDataManager;
import games.strategy.engine.history.HistoryNode;
import games.strategy.engine.history.Round;
import games.strategy.engine.history.Step;
import games.strategy.triplea.Constants;
import games.strategy.triplea.attachments.TerritoryAttachment;
import games.strategy.triplea.delegate.Matches;
import games.strategy.triplea.delegate.TechTracker;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.triplea.ai.benchmark.metrics.Metrics;

/**
 * Cuts a small position out of a finished game: a turn where the AI blundered, with as much of the
 * board emptied as can go while it still blunders about as often. The blunder is a goal the saved
 * game misses, counted over the battles at one place. All plays use the save's own dice option.
 */
final class PositionCutter {
  /** Steps from the place within which nothing is emptied. */
  private static final int NEAR = 1;

  /** How many steps deep a region is. */
  private static final int BAND = 2;

  /** Plays that measure the full board, a cut, and the finished position. */
  private static final int GAMES = 20;

  /** A cut's plays come in two batches; the second is left out when it can't change the verdict. */
  private static final int BATCH = GAMES / 2;

  /** How much less often than on the full board the blunder may happen after a cut. */
  private static final double SLACK = 0.2;

  /** Below this rate on the full board, a cut can't be told from chance in {@link #GAMES} plays. */
  private static final double REPEATS = 0.5;

  /** The turn to cut out of a save; {@code goal} is a kata goal in YAML, which that game missed. */
  record Turn(Path save, int round, String player, String goal) {}

  /** What plays the position, and where its runs go. */
  record Player(String ai, int workers, Path runs) {}

  /** How often the goal was missed. */
  record Tally(int games, int blunders, double seconds) {
    double rate() {
      return games == 0 ? 0 : (double) blunders / games;
    }

    @Override
    public String toString() {
      return String.format("%d of %d, %.1f s a play", blunders, games, seconds);
    }
  }

  /** Each territory's and player's export entry at the turn start, and what a cut leaves of it. */
  private record Board(Map<String, JsonObject> full, Map<String, JsonObject> emptied) {
    JsonObject without(final Set<String> cut) {
      final JsonObject territories = new JsonObject();
      full.forEach(
          (name, entry) -> territories.add(name, cut.contains(name) ? emptied.get(name) : entry));
      return territories;
    }
  }

  private final GameData data;
  private final Turn turn;
  private final Path folder;
  private final Player player;
  private final KataParser parser = new KataParser(AiRegistry.names(), Metrics.ids(), false, "");
  private final Board board;
  private final Path map;
  private final String seat;
  private String stopAfter;
  private int lastRound;
  private int runs;

  private PositionCutter(
      final GameData data,
      final Turn turn,
      final Path folder,
      final Player player,
      final Path map) {
    this.data = data;
    this.turn = turn;
    this.folder = folder;
    this.player = player;
    this.map = map;
    this.board = board(data, turn.player());
    this.seat =
        data.getAllianceTracker()
            .getAlliancesPlayerIsIn(data.getPlayerList().getPlayerId(turn.player()))
            .iterator()
            .next();
    this.stopAfter = turn.player();
    this.lastRound = turn.round();
  }

  /** Writes the position to {@code folder}, or nothing when the blunder doesn't repeat. */
  static void cut(final KataCatalog maps, final Turn turn, final Path folder, final Player player)
      throws IOException {
    if (Files.exists(folder)) {
      throw new IllegalArgumentException("exists already: " + folder);
    }
    final long start = System.nanoTime();
    final GameData data = GameDataManager.loadGame(turn.save()).orElseThrow();
    data.getHistory().enableSeeking(null);
    final Step step = turnStart(data, turn.round(), turn.player());
    data.getHistory().gotoStartOfNode(step);
    final var cutter = new PositionCutter(data, turn, folder, player, mapOf(maps, data));
    cutter.warnOfWhatTheExportLacks();
    cutter.findBlunder(BattleLog.countEventsBefore(step));
    final boolean done = cutter.run();
    System.out.printf(
        "%s after %d min%n",
        done ? "CUT " + folder : "NOT CUT " + folder.getFileName(),
        Math.round((System.nanoTime() - start) / 6e10));
  }

  private boolean run() throws IOException {
    Files.createDirectories(folder);
    final Tally whole = play("full board", Set.of(), GAMES, false);
    if (whole.rate() < REPEATS) {
      System.out.println("The blunder doesn't repeat often enough to cut by.");
      delete();
      return false;
    }
    final int needed = needed(whole);
    final Territory place = data.getMap().getTerritoryOrThrow(goalOf().goalPlace());
    final Set<String> removable =
        board.full().keySet().stream()
            .filter(name -> !board.full().get(name).equals(board.emptied().get(name)))
            .collect(Collectors.toCollection(TreeSet::new));
    final List<Set<String>> regions = regions(data.getMap(), place, removable);
    final Set<String> purses =
        removable.stream().filter(name -> name.startsWith("@")).collect(Collectors.toSet());
    if (!purses.isEmpty()) {
      regions.add(purses);
    }
    System.out.printf("%d regions; a cut stays with %d of %d%n", regions.size(), needed, GAMES);
    final Deque<Set<Set<String>>> kept = new ArrayDeque<>(List.of(Set.of()));
    removeAll(
        regions,
        Set.of(),
        new HashSet<>(),
        tried -> {
          final boolean survives = survives(tried, needed);
          if (survives) {
            kept.push(tried);
          }
          return survives;
        });
    // Of several tries at a cut that spoils the blunder one may pass by luck, so fresh plays
    // decide.
    Tally small = play("final", flatten(kept.peek()), GAMES, false);
    while (small.blunders() < needed && kept.size() > 1) {
      kept.pop();
      small = play("final, without the last cut", flatten(kept.peek()), GAMES, false);
    }
    final Set<Set<String>> cut = kept.peek();
    final Set<String> names = flatten(cut);
    final String lowLuck =
        data.getProperties().get(Constants.LOW_LUCK) == null
            ? "not an option of this map"
            : play("final, Low Luck", names, BATCH, true).toString();
    final long left =
        removable.stream().filter(name -> !name.startsWith("@") && !names.contains(name)).count();
    final String measured =
        String.format(
            """
            # How often %s missed the goal, build %s:
            #   full board: %s
            #   cut:        %s (%d of %d regions emptied, %d territories left as they were)
            #   Low Luck:   %s
            """,
            player.ai(),
            Path.of(System.getProperty("ai.benchmark.build", "unfrozen")).getFileName(),
            whole,
            small,
            cut.size(),
            regions.size(),
            left,
            lowLuck);
    write(names, measured + yaml(BATCH, false));
    return true;
  }

  /** The blunders in {@link #GAMES} plays that count as about as often as on the full board. */
  static int needed(final Tally whole) {
    return (int) Math.ceil((whole.rate() - SLACK) * GAMES - 1e-9);
  }

  private boolean survives(final Set<Set<String>> regions, final int needed) {
    final Set<String> names = flatten(regions);
    final Tally first = play(names.size() + " emptied", names, BATCH, false);
    // A batch with under half the needed rate isn't bad luck: about 1 in 100 for a cut that's fine.
    if (first.blunders() >= needed
        || first.blunders() + BATCH < needed
        || first.blunders() < needed / 4.0) {
      return first.blunders() >= needed;
    }
    return first.blunders() + play("  again", names, BATCH, false).blunders() >= needed;
  }

  private static Set<String> flatten(final Set<Set<String>> regions) {
    return regions.stream().flatMap(Collection::stream).collect(Collectors.toSet());
  }

  /**
   * Adds to {@code removed} as many of the items as can go with it. Tries them all at once, then
   * each half in turn, so a board that is mostly irrelevant takes few tries. {@code failed} holds
   * the sets already known not to survive.
   */
  static <T> Set<T> removeAll(
      final List<T> items,
      final Set<T> removed,
      final Set<Set<T>> failed,
      final Predicate<Set<T>> survives) {
    if (items.isEmpty()) {
      return removed;
    }
    final Set<T> all = new HashSet<>(removed);
    all.addAll(items);
    if (!failed.contains(all)) {
      if (survives.test(all)) {
        return all;
      }
      failed.add(all);
    }
    if (items.size() == 1) {
      return removed;
    }
    final int half = (items.size() + 1) / 2;
    final Set<T> first = removeAll(items.subList(0, half), removed, failed, survives);
    return removeAll(items.subList(half, items.size()), first, failed, survives);
  }

  /**
   * The {@code removable} territories more than {@link #NEAR} steps from the place, in connected
   * chunks of at most {@link #BAND} steps of distance, the farthest first.
   */
  static List<Set<String>> regions(
      final GameMap map, final Territory place, final Set<String> removable) {
    final Map<Integer, Set<Territory>> bands = new TreeMap<>(Comparator.reverseOrder());
    for (final Territory territory : map.getTerritories()) {
      final int distance = map.getDistance(place, territory);
      if (distance < 0 || distance > NEAR) {
        final int band = distance < 0 ? Integer.MAX_VALUE : (distance - NEAR - 1) / BAND;
        bands.computeIfAbsent(band, b -> new HashSet<>()).add(territory);
      }
    }
    final List<Set<String>> regions = new ArrayList<>();
    for (final Set<Territory> band : bands.values()) {
      while (!band.isEmpty()) {
        final Set<String> region = new TreeSet<>();
        final Deque<Territory> open = new ArrayDeque<>(List.of(band.iterator().next()));
        band.remove(open.peek());
        while (!open.isEmpty()) {
          final Territory territory = open.remove();
          if (removable.contains(territory.getName())) {
            region.add(territory.getName());
          }
          map.getNeighbors(territory).stream().filter(band::remove).forEach(open::add);
        }
        if (!region.isEmpty()) {
          regions.add(region);
        }
      }
    }
    return regions;
  }

  private static Board board(final GameData data, final String mover) {
    final Map<String, JsonObject> full = new TreeMap<>();
    final Map<String, JsonObject> emptied = new TreeMap<>();
    for (final Territory territory : data.getMap().getTerritories()) {
      full.put(territory.getName(), StartPosition.entry(territory, unit -> true));
      emptied.put(territory.getName(), StartPosition.entry(territory, stays(territory)));
    }
    for (final GamePlayer power : data.getPlayerList()) {
      final JsonObject entry = StartPosition.entry(power);
      full.put("@" + power.getName(), entry);
      final JsonObject broke = entry.deepCopy();
      if (!power.getName().equals(mover)) {
        broke.getAsJsonObject("u").addProperty("res|" + Constants.PUS, 0);
      }
      emptied.put("@" + power.getName(), broke);
    }
    return new Board(full, emptied);
  }

  /**
   * What a cut leaves in a territory: at capitals and factories the buildings, guns and units too
   * slow to go anywhere, so that no AI sees a free capital to take or its own to save.
   */
  static Predicate<Unit> stays(final Territory territory) {
    final boolean stronghold =
        !territory.isWater()
            && (TerritoryAttachment.get(territory).map(TerritoryAttachment::isCapital).orElse(false)
                || territory.getUnitCollection().anyMatch(Matches.unitCanProduceUnits()));
    return unit ->
        stronghold
            && (Matches.unitIsInfrastructure().test(unit)
                || unit.getUnitAttachment().getMovement(unit.getOwner()) <= 1);
  }

  static Step turnStart(final GameData data, final int round, final String player) {
    return BattleLog.nodes((HistoryNode) data.getHistory().getRoot())
        .filter(Step.class::isInstance)
        .map(Step.class::cast)
        .filter(step -> ((Round) step.getParent()).getRoundNo() == round)
        .filter(step -> step.getPlayerId().map(p -> p.getName().equals(player)).orElse(false))
        .filter(step -> !StartPosition.isBidStep(step.getStepName()))
        .findFirst()
        .orElseThrow(
            () -> new IllegalArgumentException("no turn of " + player + " in round " + round));
  }

  /** The kata map the save was played on, by the game's name. */
  private static Path mapOf(final KataCatalog maps, final GameData data) {
    return maps.all().stream()
        .map(Kata::start)
        .filter(start -> start.kind() == Kata.StartKind.MAP && start.human() == null)
        .map(Kata.Start::file)
        .filter(
            file ->
                GameParser.parse(file, false)
                    .map(game -> game.getGameName().equals(data.getGameName()))
                    .orElse(false))
        .findFirst()
        .orElseThrow(
            () -> new IllegalArgumentException("no kata has the map " + data.getGameName()));
  }

  private void warnOfWhatTheExportLacks() {
    for (final GamePlayer power : data.getPlayerList()) {
      final var tech = TechTracker.getCurrentTechAdvances(power, data.getTechnologyFrontier());
      if (!tech.isEmpty()) {
        System.out.printf("WARNING %s's tech is lost in the position: %s%n", power.getName(), tech);
      }
    }
    for (final Territory territory : data.getMap().getTerritories()) {
      if (territory.getUnitCollection().anyMatch(Matches.unitHasTakenSomeBombingUnitDamage())) {
        System.out.println("WARNING bombing damage is lost in the position: " + territory);
      }
    }
  }

  /** Sets where a play stops: after the turn in which the saved game first missed the goal. */
  private void findBlunder(final int eventsBefore) throws IOException {
    final Kata kata = goalOf();
    if (kata.goalPlace() == null || !kata.goal().isEmpty()) {
      throw new IllegalArgumentException(
          "the goal needs a place, with tuv_swing or max_lost there and nothing else");
    }
    Goal.check(kata, data);
    final List<String> turnOrder =
        Stream.iterate(0, i -> i < data.getSequence().size(), i -> i + 1)
            .map(i -> data.getSequence().getStep(i))
            .filter(step -> step.getPlayerId() != null && !StartPosition.isBidStep(step.getName()))
            .map(step -> step.getPlayerId().getName())
            .distinct()
            .toList();
    final Map<String, Object> blunder =
        blunder(
            BattleLog.read(turn.save(), seat, eventsBefore),
            turn,
            turnOrder,
            battles -> Goal.met(kata, data, battles));
    stopAfter = (String) blunder.get("attacker");
    lastRound = (Integer) blunder.get("round");
    System.out.printf("BLUNDER round %d, %s attack %s%n", lastRound, stopAfter, blunder);
  }

  /** The battle that made the game miss the goal, before the player's next turn. */
  static Map<String, Object> blunder(
      final List<Map<String, Object>> battles,
      final Turn turn,
      final List<String> turnOrder,
      final Predicate<List<Map<String, Object>>> met) {
    for (int i = 0; i < battles.size(); i++) {
      final Map<String, Object> battle = battles.get(i);
      final int round = (Integer) battle.get("round");
      final boolean beforeNextTurn =
          round == turn.round()
              || round == turn.round() + 1
                  && turnOrder.indexOf((String) battle.get("attacker"))
                      < turnOrder.indexOf(turn.player());
      if (!beforeNextTurn) {
        break;
      }
      if (!met.test(battles.subList(0, i + 1))) {
        return battle;
      }
    }
    throw new IllegalArgumentException(
        "the saved game meets the goal until "
            + turn.player()
            + "'s next turn; was the mistake made in another turn?");
  }

  private Kata goalOf() {
    return parser.parse(folder, yaml(1, false));
  }

  private String yaml(final int games, final boolean lowLuck) {
    return String.format(
        """
        description: "%s round %d, cut from %s; not reviewed yet"
        start:
          map: %s
          human: "position.jsonl@%d@%s"
        %sseats: ["%s"]
        goal: %s
        limits: {rounds: %d, stop_after: "%s", min_games: %d, max_games: %d}
        """,
        turn.player(),
        turn.round(),
        turn.save().getFileName(),
        folder.toAbsolutePath().normalize().relativize(map.toAbsolutePath().normalize()),
        turn.round(),
        turn.player(),
        lowLuck ? "props: {" + Constants.LOW_LUCK + ": true}\n" : "",
        seat,
        turn.goal(),
        lastRound,
        stopAfter,
        games,
        games);
  }

  private void write(final Set<String> cut, final String yaml) throws IOException {
    Files.writeString(
        folder.resolve("position.jsonl"),
        StartPosition.export(data, turn.round(), turn.player(), board.without(cut)));
    Files.writeString(folder.resolve(KataParser.DESCRIPTOR), yaml);
  }

  private void delete() throws IOException {
    Files.delete(folder.resolve("position.jsonl"));
    Files.delete(folder.resolve(KataParser.DESCRIPTOR));
    Files.delete(folder);
  }

  /** Plays the position without the {@code cut} territories' units. */
  private Tally play(
      final String label, final Set<String> cut, final int games, final boolean lowLuck) {
    try {
      write(cut, yaml(games, lowLuck));
      final Path run = Files.createDirectories(player.runs().resolve(String.valueOf(runs++)));
      final Path record = run.resolve("games.jsonl");
      try (JsonlWriter snapshots = new JsonlWriter(run.resolve("snapshots.jsonl"));
          JsonlWriter steps = new JsonlWriter(run.resolve("steps.jsonl"));
          JsonlWriter out = new JsonlWriter(record)) {
        new WorkerPool(
                folder.toAbsolutePath().getParent(),
                run,
                player.ai(),
                player.workers(),
                List.of(parser.parse(folder)),
                new WorkerPool.Writers(snapshots, steps, out),
                null,
                null,
                false,
                "")
            .run();
      }
      final Tally tally = tally(Files.readAllLines(record).stream().map(JsonlWriter::parse));
      if (tally.games() < games) {
        throw new IllegalStateException(games - tally.games() + " plays failed, see " + run);
      }
      System.out.printf("PLAYED %s: %s (%s)%n", label, tally, run);
      return tally;
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    } catch (final InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("Interrupted waiting for workers", e);
    }
  }

  static Tally tally(final Stream<Map<String, Object>> games) {
    final var ok = games.filter(game -> "ok".equals(game.get("status"))).toList();
    return new Tally(
        ok.size(),
        (int) ok.stream().filter(game -> Boolean.FALSE.equals(game.get("goal_met"))).count(),
        ok.stream()
            .mapToDouble(game -> ((Number) game.get("wall_seconds")).doubleValue())
            .average()
            .orElse(0));
  }
}
