package org.triplea.ai.benchmark.runner;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import games.strategy.engine.data.CompositeChange;
import games.strategy.engine.data.GameData;
import games.strategy.engine.data.GamePlayer;
import games.strategy.engine.data.GameStep;
import games.strategy.engine.data.Resource;
import games.strategy.engine.data.Territory;
import games.strategy.engine.data.Unit;
import games.strategy.engine.data.UnitType;
import games.strategy.engine.data.changefactory.ChangeFactory;
import games.strategy.engine.framework.ServerGame;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;
import org.triplea.java.collections.IntegerMap;

/**
 * A player's turn start put on the kata's map XML: a hand-made {@link Kata.Position}, or a human
 * game's position from a forum-save export (JSONL: a {@code meta} record with the game options, a
 * {@code position} record per player turn start, {@code step} records). Rebuilding rather than
 * loading the save reaches the 1.x-era saves the current engine can't deserialize. It sets owners,
 * units with hits, transport cargo, unplaced units and resources; tech advances, v3 factory damage
 * and per-unit flags are not in the export. A territory the position doesn't name keeps the map's
 * own setup, or only its owner when the position starts from a clear board.
 */
final class StartPosition {
  private final int round;
  private final String player;
  private final boolean clear;
  private final JsonObject options;
  private final JsonObject territories;

  private StartPosition(
      final int round,
      final String player,
      final boolean clear,
      final JsonObject options,
      final JsonObject territories) {
    this.round = round;
    this.player = player;
    this.clear = clear;
    this.options = options;
    this.territories = territories;
  }

  static StartPosition of(final Kata.Position position) {
    return new StartPosition(
        position.round(),
        position.player(),
        position.clear(),
        new JsonObject(),
        position.territories());
  }

  static StartPosition read(final Kata.Human spec) {
    JsonObject meta = null;
    JsonObject candidate = null;
    JsonObject position = null;
    try (BufferedReader reader = Files.newBufferedReader(spec.export())) {
      String line;
      while (position == null && (line = reader.readLine()) != null) {
        // Most lines are events; skip them before parsing.
        if (!line.startsWith("{\"t\":\"meta\"")
            && !line.startsWith("{\"t\":\"position\"")
            && !line.startsWith("{\"t\":\"step\"")) {
          continue;
        }
        final JsonObject o = JsonParser.parseString(line).getAsJsonObject();
        switch (o.get("t").getAsString()) {
          case "meta" -> meta = o;
          case "position" -> {
            final boolean match =
                o.has("player")
                    && !o.get("player").isJsonNull()
                    && o.get("round").getAsInt() == spec.round()
                    && o.get("player").getAsString().equals(spec.player());
            candidate = match ? o : null;
          }
          case "step" -> {
            // A position that only opens the player's round-1 bid steps is not the turn start.
            if (candidate != null) {
              if (!isBidStep(o.get("step").getAsString())) {
                position = candidate;
              }
              candidate = null;
            }
          }
          default -> {}
        }
      }
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
    if (meta == null || position == null) {
      throw new IllegalArgumentException(
          "No turn start for "
              + spec.player()
              + " in round "
              + spec.round()
              + ": "
              + spec.export());
    }
    return new StartPosition(
        spec.round(),
        spec.player(),
        false,
        meta.getAsJsonObject("options"),
        position.getAsJsonObject("territories"));
  }

  static boolean isBidStep(final String stepName) {
    return stepName.toLowerCase().contains("bid");
  }

  /**
   * A forum-save export that holds one turn start, for {@link #read}: the options {@code data} is
   * played with, and the board as {@link #entry} describes each territory and player.
   */
  static String export(
      final GameData data, final int round, final String player, final JsonObject territories) {
    final JsonObject options = new JsonObject();
    data.getProperties()
        .getEditablePropertiesByName()
        .keySet()
        .forEach(
            name -> {
              final Object value = data.getProperties().get(name);
              if (value != null) {
                options.addProperty(name, String.valueOf(value));
              }
            });
    final JsonObject meta = new JsonObject();
    meta.addProperty("t", "meta");
    meta.add("options", options);
    final JsonObject position = new JsonObject();
    position.addProperty("t", "position");
    position.addProperty("round", round);
    position.addProperty("player", player);
    position.add("territories", territories);
    final JsonObject step = new JsonObject();
    step.addProperty("t", "step");
    step.addProperty("round", round);
    step.addProperty("step", "turn start");
    step.addProperty("player", player);
    return meta + "\n" + position + "\n" + step + "\n";
  }

  /** A territory as the export writes it, with only the units to {@code keep}. */
  static JsonObject entry(final Territory territory, final Predicate<Unit> keep) {
    final JsonObject units = new JsonObject();
    final Map<Unit, JsonObject> loads = new LinkedHashMap<>();
    for (final Unit unit : territory.getUnitCollection().getMatches(keep)) {
      count(units, key(unit) + (unit.getHits() > 0 ? "|hit" + unit.getHits() : ""));
      if (unit.getTransportedBy() != null) {
        count(loads.computeIfAbsent(unit.getTransportedBy(), t -> new JsonObject()), key(unit));
      }
    }
    final JsonObject entry = new JsonObject();
    entry.addProperty("o", territory.getOwner().getName());
    entry.add("u", units);
    if (!loads.isEmpty()) {
      final JsonArray cargo = new JsonArray();
      loads.forEach(
          (transport, load) -> {
            final JsonObject loaded = new JsonObject();
            loaded.addProperty("by", key(transport));
            loaded.add("u", load);
            cargo.add(loaded);
          });
      entry.add("cargo", cargo);
    }
    return entry;
  }

  /** A player's unplaced units and resources as the export writes them under {@code @<player>}. */
  static JsonObject entry(final GamePlayer player) {
    final JsonObject units = new JsonObject();
    for (final Resource resource : player.getData().getResourceList().getResources()) {
      units.addProperty("res|" + resource.getName(), player.getResources().getQuantity(resource));
    }
    player.getUnitCollection().getUnits().forEach(unit -> count(units, key(unit)));
    final JsonObject entry = new JsonObject();
    entry.add("u", units);
    return entry;
  }

  private static String key(final Unit unit) {
    return unit.getOwner().getName() + "|" + unit.getType().getName();
  }

  private static void count(final JsonObject units, final String key) {
    units.addProperty(key, (units.has(key) ? units.get(key).getAsInt() : 0) + 1);
  }

  /**
   * The game options the human game was played with that the map also has, by name; bids are left
   * out since the position already holds the bid units.
   */
  Map<String, String> options(final GameData data) {
    final Map<String, String> out = new TreeMap<>();
    final var editable = data.getProperties().getEditablePropertiesByName();
    for (final Map.Entry<String, JsonElement> e : options.entrySet()) {
      if (editable.containsKey(e.getKey()) && !e.getKey().toLowerCase().endsWith(" bid")) {
        out.put(e.getKey(), e.getValue().getAsString());
      }
    }
    return out;
  }

  /**
   * Runs the game-init steps, injects the position, marks the round-1 bid steps as run and jumps to
   * the player's first step of the round. Returns what the map lacks (eg: a unit type), which the
   * position then goes without.
   */
  List<String> apply(final ServerGame game) {
    final GameData data = game.getData();
    while (data.getSequence().getStep().getPlayerId() == null) {
      game.runNextStep();
    }
    final List<String> missing = new ArrayList<>();
    try (GameData.Unlocker ignored = data.acquireWriteLock()) {
      data.performChange(inject(data, missing));
      GameStep first = null;
      for (final GameStep s : data.getSequence()) {
        if (isBidStep(s.getName())) {
          while (s.getMaxRunCount() > 0 && !s.hasReachedMaxRunCount()) {
            s.incrementRunCount();
          }
        } else if (first == null
            && s.getPlayerId() != null
            && player.equals(s.getPlayerId().getName())) {
          first = s;
        }
      }
      if (first == null) {
        throw new IllegalArgumentException("No step for " + player);
      }
      data.getSequence().setRoundAndStep(round, first.getDisplayName(), first.getPlayerId());
      final GameStep landed = data.getSequence().getStep();
      if (!landed.getName().equals(first.getName()) || data.getSequence().getRound() != round) {
        throw new IllegalStateException(
            "setRoundAndStep landed on " + landed.getName() + " instead of " + first.getName());
      }
    }
    return missing;
  }

  /** What the position names that the map lacks. */
  List<String> missing(final GameData data) {
    final List<String> missing = new ArrayList<>();
    if (data.getPlayerList().getPlayerId(player) == null) {
      missing.add("player " + player);
    }
    inject(data, missing);
    return missing;
  }

  private CompositeChange inject(final GameData data, final List<String> missing) {
    final CompositeChange change = new CompositeChange();
    if (clear) {
      for (final Territory t : data.getMap().getTerritories()) {
        if (!territories.has(t.getName())) {
          change.add(ChangeFactory.removeUnits(t, new ArrayList<>(t.getUnits())));
        }
      }
    }
    for (final Map.Entry<String, JsonElement> te : territories.entrySet()) {
      final JsonObject tj = te.getValue().getAsJsonObject();
      if (te.getKey().startsWith("@")) {
        injectPlayer(data, te.getKey().substring(1), tj, change, missing);
      } else {
        injectTerritory(data, te.getKey(), tj, change, missing);
      }
    }
    return change;
  }

  /** An {@code @<player>} entry: the player's unplaced units and resources. */
  private static void injectPlayer(
      final GameData data,
      final String name,
      final JsonObject entry,
      final CompositeChange change,
      final List<String> missing) {
    final GamePlayer p = data.getPlayerList().getPlayerId(name);
    if (p == null) {
      missing.add("player " + name);
      return;
    }
    change.add(ChangeFactory.removeUnits(p, new ArrayList<>(p.getUnitCollection().getUnits())));
    final List<Unit> add = new ArrayList<>();
    for (final Map.Entry<String, JsonElement> ue : entry.getAsJsonObject("u").entrySet()) {
      final String[] k = ue.getKey().split("\\|");
      final int n = ue.getValue().getAsInt();
      if (k[0].equals("res")) {
        final Resource r = data.getResourceList().getResourceOptional(k[1]).orElse(null);
        if (r == null) {
          missing.add("resource " + k[1]);
          continue;
        }
        change.add(ChangeFactory.changeResourcesChange(p, r, n - p.getResources().getQuantity(r)));
      } else {
        final UnitType ut = data.getUnitTypeList().getUnitType(k[1]).orElse(null);
        if (ut == null) {
          missing.add("unit type " + k[1]);
          continue;
        }
        add.addAll(ut.create(n, p));
      }
    }
    change.add(ChangeFactory.addUnits(p, add));
  }

  /** A territory: owner ({@code o}), units by "owner|type[|hitN]" ({@code u}) and {@code cargo}. */
  private static void injectTerritory(
      final GameData data,
      final String name,
      final JsonObject entry,
      final CompositeChange change,
      final List<String> missing) {
    final Territory t = data.getMap().getTerritoryOrNull(name);
    if (t == null) {
      missing.add("territory " + name);
      return;
    }
    final GamePlayer owner;
    if (!entry.has("o")) {
      owner = t.getOwner();
    } else if (entry.get("o").isJsonNull()) {
      owner = data.getPlayerList().getNullPlayer();
    } else {
      owner = data.getPlayerList().getPlayerId(entry.get("o").getAsString());
    }
    if (owner == null) {
      missing.add("owner " + entry.get("o") + " of " + name);
    } else if (!owner.equals(t.getOwner())) {
      change.add(ChangeFactory.changeOwner(t, owner));
    }
    change.add(ChangeFactory.removeUnits(t, new ArrayList<>(t.getUnitCollection().getUnits())));
    final List<Unit> add = new ArrayList<>();
    final IntegerMap<Unit> hits = new IntegerMap<>();
    final Map<String, List<Unit>> byKey = new HashMap<>();
    for (final Map.Entry<String, JsonElement> ue : entry.getAsJsonObject("u").entrySet()) {
      final String[] k = ue.getKey().split("\\|");
      final GamePlayer up = data.getPlayerList().getPlayerId(k[0]);
      final UnitType ut = data.getUnitTypeList().getUnitType(k[1]).orElse(null);
      if (up == null || ut == null) {
        missing.add("unit " + ue.getKey() + " in " + name);
        continue;
      }
      final List<Unit> us = ut.create(ue.getValue().getAsInt(), up);
      if (k.length > 2 && k[2].startsWith("hit")) {
        us.forEach(u -> hits.put(u, Integer.parseInt(k[2].substring(3))));
      }
      add.addAll(us);
      byKey.computeIfAbsent(k[0] + "|" + k[1], x -> new ArrayList<>()).addAll(us);
    }
    change.add(ChangeFactory.addUnits(t, add));
    if (!hits.isEmpty()) {
      change.add(ChangeFactory.unitsHit(hits, List.of(t)));
    }
    if (!entry.has("cargo")) {
      return;
    }
    for (final JsonElement ce : entry.getAsJsonArray("cargo")) {
      final JsonObject c = ce.getAsJsonObject();
      final List<Unit> transports = byKey.get(c.get("by").getAsString());
      if (transports == null || transports.isEmpty()) {
        missing.add("transport " + c.get("by") + " in " + name);
        continue;
      }
      final Unit transport = transports.remove(0);
      for (final Map.Entry<String, JsonElement> ue : c.getAsJsonObject("u").entrySet()) {
        final List<Unit> pool = byKey.get(ue.getKey());
        for (int i = 0; i < ue.getValue().getAsInt() && pool != null && !pool.isEmpty(); i++) {
          change.add(
              ChangeFactory.unitPropertyChange(
                  pool.remove(0), transport, Unit.PropertyName.TRANSPORTED_BY));
        }
      }
    }
  }
}
