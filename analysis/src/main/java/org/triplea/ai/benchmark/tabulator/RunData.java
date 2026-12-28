package org.triplea.ai.benchmark.tabulator;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * One run folder's raw data. The tabulator shares no code with the runner, only the file schema, so
 * old runs can be re-tabulated after the analysis changes.
 */
record RunData(
    String dir,
    JsonObject info,
    List<JsonObject> games,
    List<JsonObject> snapshots,
    List<JsonObject> steps) {
  static final int SCHEMA = 1;

  static RunData read(final Path dir) throws IOException {
    final JsonObject info =
        JsonParser.parseString(Files.readString(dir.resolve("run.json"))).getAsJsonObject();
    if (info.get("schema").getAsInt() != SCHEMA) {
      throw new IllegalArgumentException(
          "run.json schema " + info.get("schema") + " is not " + SCHEMA + ": " + dir);
    }
    final Path stepsFile = dir.resolve("steps.jsonl");
    return new RunData(
        dir.toString(),
        info,
        readJsonl(dir.resolve("games.jsonl")),
        readJsonl(dir.resolve("snapshots.jsonl")),
        Files.exists(stepsFile) ? readJsonl(stepsFile) : List.of());
  }

  Scorecard.RunInfo runInfo() {
    return new Scorecard.RunInfo(
        dir,
        info.get("ai").getAsString(),
        info.get("git_sha").getAsString(),
        info.get("started_at").getAsString());
  }

  /**
   * The seat's games. A run folder written when the runner also played a control AI holds that
   * arm's games too; only the AI under test counts.
   */
  List<JsonObject> games(final String kata, final String seat) {
    return games.stream()
        .filter(g -> g.get("kata").getAsString().equals(kata))
        .filter(g -> g.get("seat").getAsString().equals(seat))
        .filter(g -> !g.has("arm") || g.get("arm").getAsString().equals("experimental"))
        .toList();
  }

  /** The final snapshot of each finished game. */
  List<JsonObject> finals(final List<JsonObject> seatGames) {
    final Set<String> ids = finishedIds(seatGames);
    return snapshots.stream()
        .filter(s -> s.get("last").getAsBoolean() && ids.contains(s.get("game").getAsString()))
        .toList();
  }

  /** The turn-end snapshots of the finished games. */
  List<JsonObject> turnSnapshots(final List<JsonObject> seatGames) {
    final Set<String> ids = finishedIds(seatGames);
    return snapshots.stream()
        .filter(s -> !s.get("last").getAsBoolean() && ids.contains(s.get("game").getAsString()))
        .toList();
  }

  /**
   * Each finished game's last snapshot of every round, by round counted from 1 at the kata's first
   * round.
   */
  List<TreeMap<Integer, JsonObject>> roundEnds(final List<JsonObject> seatGames) {
    final Set<String> ids = finishedIds(seatGames);
    final Map<String, List<JsonObject>> byGame =
        snapshots.stream()
            .filter(s -> ids.contains(s.get("game").getAsString()))
            .collect(Collectors.groupingBy(s -> s.get("game").getAsString()));
    return byGame.values().stream().map(RunData::byRound).toList();
  }

  /** The battles of each finished game that recorded them, by game id. */
  Map<String, List<Battle>> battles(final List<JsonObject> seatGames) {
    final Set<String> ids = finishedIds(seatGames);
    final Map<String, List<JsonObject>> snapshotsByGame =
        snapshots.stream().collect(Collectors.groupingBy(s -> s.get("game").getAsString()));
    return seatGames.stream()
        .filter(g -> g.has("battles") && ids.contains(g.get("game").getAsString()))
        .collect(
            Collectors.toMap(
                g -> g.get("game").getAsString(),
                g -> {
                  final int before = roundsBefore(snapshotsByGame.get(g.get("game").getAsString()));
                  return g.getAsJsonArray("battles").asList().stream()
                      .map(b -> Battle.of(b.getAsJsonObject(), before))
                      .toList();
                }));
  }

  /** How many rounds the kata's start position had already seen. */
  private static int roundsBefore(final List<JsonObject> gameSnapshots) {
    return gameSnapshots.stream().mapToInt(s -> s.get("round").getAsInt()).min().orElseThrow() - 1;
  }

  private static TreeMap<Integer, JsonObject> byRound(final List<JsonObject> gameSnapshots) {
    final int before = roundsBefore(gameSnapshots);
    return gameSnapshots.stream()
        .collect(
            Collectors.toMap(
                s -> s.get("round").getAsInt() - before,
                s -> s,
                (a, b) -> a.get("turn_index").getAsInt() > b.get("turn_index").getAsInt() ? a : b,
                TreeMap::new));
  }

  /** Step records of the finished games. */
  List<JsonObject> stepRecords(final List<JsonObject> seatGames) {
    final Set<String> ids = finishedIds(seatGames);
    return steps.stream().filter(s -> ids.contains(s.get("game").getAsString())).toList();
  }

  private static Set<String> finishedIds(final List<JsonObject> seatGames) {
    return seatGames.stream()
        .filter(g -> g.get("status").getAsString().equals("ok"))
        .map(g -> g.get("game").getAsString())
        .collect(Collectors.toSet());
  }

  private static List<JsonObject> readJsonl(final Path file) throws IOException {
    try (var lines = Files.lines(file)) {
      return lines
          .filter(line -> !line.isBlank())
          .map(line -> JsonParser.parseString(line).getAsJsonObject())
          .toList();
    }
  }

  /** The kata descriptors this run resolved. */
  List<JsonObject> kata() {
    return info.getAsJsonArray("kata").asList().stream().map(JsonElement::getAsJsonObject).toList();
  }
}
