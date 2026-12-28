package org.triplea.ai.benchmark.tabulator;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import javax.annotation.Nullable;

/**
 * One battle as {@code games.jsonl} records it, from the seat's side. {@code round} counts from 1
 * at the kata's first round. {@code power} is the seat's power that lost the most, null when none
 * lost anything; {@code net} is the TUV the seat lost beyond what it killed.
 */
record Battle(
    int round,
    String place,
    boolean water,
    String attacker,
    boolean seatAttacks,
    @Nullable String power,
    int net,
    boolean forced,
    String lost,
    String killed) {
  /** The least net TUV that makes a lost battle lopsided: about two tanks and an infantry. */
  static final int LOPSIDED = 15;

  /** Below this share of its starting TUV a power is a remnant, with nothing left to save. */
  private static final double REMNANT = 0.25;

  static Battle of(final JsonObject json, final int roundsBefore) {
    final JsonObject seat = json.getAsJsonObject("seat");
    final JsonObject enemy = json.getAsJsonObject("enemy");
    final JsonElement power = seat.get("power");
    return new Battle(
        json.get("round").getAsInt() - roundsBefore,
        json.get("place").getAsString(),
        json.get("water").getAsBoolean(),
        json.get("attacker").getAsString(),
        json.get("seat_attacks").getAsBoolean(),
        power.isJsonNull() ? null : power.getAsString(),
        seat.get("lost_tuv").getAsInt() - enemy.get("lost_tuv").getAsInt(),
        !power.isJsonNull() && isForced(seat, json.get("round").getAsInt()),
        units(seat),
        units(enemy));
  }

  boolean isLopsided() {
    return net >= LOPSIDED;
  }

  /**
   * Whether the power had no way out, by a simple rule: its capital falls this round or the next,
   * it is a remnant, or it hadn't had a turn yet, so the start position decided the battle.
   */
  private static boolean isForced(final JsonObject seat, final int round) {
    final JsonElement capitalFalls = seat.get("capital_falls");
    return (!capitalFalls.isJsonNull() && capitalFalls.getAsInt() <= round + 1)
        || seat.get("power_tuv").getAsInt() < REMNANT * seat.get("power_start_tuv").getAsInt()
        || !seat.get("power_moved").getAsBoolean();
  }

  /** Eg: {@code "2 fighter, 1 carrier"}, all the side's powers together. */
  private static String units(final JsonObject side) {
    final Map<String, Integer> units = new TreeMap<>();
    for (final JsonElement power : side.getAsJsonObject("lost").asMap().values()) {
      power
          .getAsJsonObject()
          .asMap()
          .forEach((type, n) -> units.merge(type, n.getAsInt(), Integer::sum));
    }
    return units.entrySet().stream()
        .map(e -> e.getValue() + " " + e.getKey())
        .collect(Collectors.joining(", "));
  }
}
