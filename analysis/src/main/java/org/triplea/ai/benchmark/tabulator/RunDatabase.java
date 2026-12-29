package org.triplea.ai.benchmark.tabulator;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;
import java.util.TreeMap;
import java.util.stream.Stream;
import javax.annotation.Nullable;

/**
 * Loads every run folder found into one SQLite file, to query across runs. The run folders stay the
 * source: the file is rebuilt from them each time.
 *
 * <p>Args: the file to write, then folders that hold run folders. The {@code query} system property
 * names a query to print afterwards.
 */
public final class RunDatabase {
  private static final List<String> SCHEMA =
      List.of(
          """
          create table runs (run integer primary key, dir text, stored int, ai text, git_sha text,
            git_describe text, git_dirty int, benchmark_sha text, benchmark_dirty int,
            thorough int, started_at text, ended_at text, answer text)""",
          """
          create table games (run int, kata text, seat text, game text, reference_ai text,
            status text, end text, winner text, score real, rounds int, wall_seconds real, goal_met int,
            tuv_swing int, save text,
            primary key (run, game))""",
          """
          create table rounds (run int, kata text, seat text, game text, round int, metric text,
            seat_value real, enemy_value real, gap real, primary key (run, game, round, metric))""",
          """
          create table battles (run int, kata text, seat text, game text, round int, place text,
            water int, attacker text, seat_attacks int, power text, net int, lopsided int,
            forced int, lost text, killed text)""",
          "create index rounds_by_metric on rounds (kata, seat, metric, round)");

  private RunDatabase() {}

  public static void main(final String[] args) throws IOException, SQLException {
    final Path file = Path.of(args[0]);
    Files.deleteIfExists(file);
    try (Connection db = DriverManager.getConnection("jdbc:sqlite:" + file)) {
      db.setAutoCommit(false);
      try (Statement statement = db.createStatement()) {
        for (final String table : SCHEMA) {
          statement.execute(table);
        }
      }
      int run = 0;
      for (int i = 1; i < args.length; i++) {
        for (final Path dir : runDirs(Path.of(args[i]))) {
          insert(db, ++run, dir);
        }
      }
      db.commit();
      final String query = System.getProperty("query", "");
      if (query.isBlank()) {
        System.out.println("DATABASE " + file + " (" + run + " runs)");
      } else {
        try (Statement statement = db.createStatement();
            ResultSet rows = statement.executeQuery(query)) {
          print(rows);
        }
      }
    }
  }

  private static List<Path> runDirs(final Path parent) throws IOException {
    if (!Files.isDirectory(parent)) {
      return List.of();
    }
    try (Stream<Path> dirs = Files.list(parent)) {
      return dirs.filter(d -> Files.exists(d.resolve("run.json")))
          .filter(d -> Files.exists(d.resolve("snapshots.jsonl")))
          .sorted()
          .toList();
    }
  }

  private static void insert(final Connection db, final int run, final Path dir)
      throws IOException, SQLException {
    final RunData data = RunData.read(dir);
    final JsonObject info = data.info();
    insert(
        db,
        "runs",
        List.<Object[]>of(
            new Object[] {
              run,
              dir.toString(),
              dir.toString().contains("/results/"),
              text(info, "ai"),
              text(info, "git_sha"),
              text(info, "git_describe"),
              text(info, "git_dirty"),
              text(info, "benchmark_sha"),
              text(info, "benchmark_dirty"),
              text(info, "thorough"),
              text(info, "started_at"),
              text(info, "ended_at"),
              text(info, "answer")
            }));
    final List<Object[]> games = new ArrayList<>();
    final List<Object[]> rounds = new ArrayList<>();
    final List<Object[]> battles = new ArrayList<>();
    for (final JsonObject kata : data.kata()) {
      final String name = text(kata, "name");
      for (final JsonElement seatName : kata.getAsJsonArray("seats")) {
        final String seat = seatName.getAsString();
        final List<JsonObject> seatGames = data.games(name, seat);
        for (final JsonObject game : seatGames) {
          final boolean finished = "ok".equals(text(game, "status"));
          games.add(
              new Object[] {
                run,
                name,
                seat,
                text(game, "game"),
                text(kata, "reference_ai"),
                text(game, "status"),
                text(game, "end"),
                text(game, "winner"),
                finished ? ScorecardBuilder.score(game, seat) : null,
                text(game, "rounds"),
                text(game, "wall_seconds"),
                text(game, "goal_met"),
                text(game, "tuv_swing"),
                save(dir, text(game, "game"))
              });
        }
        for (final TreeMap<Integer, JsonObject> game : data.roundEnds(seatGames)) {
          game.forEach((round, snapshot) -> rounds.addAll(rows(run, name, seat, round, snapshot)));
        }
        data.battles(seatGames)
            .forEach((game, all) -> all.forEach(b -> battles.add(row(run, name, seat, game, b))));
      }
    }
    insert(db, "games", games);
    insert(db, "rounds", rounds);
    insert(db, "battles", battles);
  }

  /** The finished game's save, or null in a run stored without them. */
  @Nullable
  private static String save(final Path dir, final String game) {
    final Path save = dir.resolve("saves").resolve(game.replace('/', '-') + ".tsvg");
    return Files.exists(save) ? save.toString() : null;
  }

  private static Object[] row(
      final int run, final String kata, final String seat, final String game, final Battle b) {
    return new Object[] {
      run,
      kata,
      seat,
      game,
      b.round(),
      b.place(),
      b.water(),
      b.attacker(),
      b.seatAttacks(),
      b.power(),
      b.net(),
      b.isLopsided(),
      b.forced(),
      b.lost(),
      b.killed()
    };
  }

  private static List<Object[]> rows(
      final int run,
      final String kata,
      final String seat,
      final int round,
      final JsonObject snapshot) {
    return snapshot.getAsJsonObject("metrics").entrySet().stream()
        .map(
            metric -> {
              final JsonObject value = metric.getValue().getAsJsonObject();
              return new Object[] {
                run,
                kata,
                seat,
                text(snapshot, "game"),
                round,
                metric.getKey(),
                value.get("seat").getAsDouble(),
                value.get("enemy").getAsDouble(),
                value.get("gap").getAsDouble()
              };
            })
        .toList();
  }

  private static void insert(final Connection db, final String table, final List<Object[]> rows)
      throws SQLException {
    if (rows.isEmpty()) {
      return;
    }
    final String values = "?, ".repeat(rows.get(0).length - 1) + "?";
    try (PreparedStatement insert =
        db.prepareStatement("insert into " + table + " values (" + values + ")")) {
      for (final Object[] row : rows) {
        for (int i = 0; i < row.length; i++) {
          insert.setObject(i + 1, row[i]);
        }
        insert.addBatch();
      }
      insert.executeBatch();
    }
  }

  /** A field as text, for SQLite to convert by the column's type; null when missing. */
  private static String text(final JsonObject object, final String field) {
    final JsonElement value = object.get(field);
    if (value == null || value.isJsonNull()) {
      return null;
    }
    final String text = value.getAsString();
    return switch (text) {
      case "true" -> "1";
      case "false" -> "0";
      default -> text;
    };
  }

  private static void print(final ResultSet rows) throws SQLException {
    final int columns = rows.getMetaData().getColumnCount();
    final StringJoiner header = new StringJoiner("\t");
    for (int i = 1; i <= columns; i++) {
      header.add(rows.getMetaData().getColumnLabel(i));
    }
    System.out.println(header);
    while (rows.next()) {
      final StringJoiner line = new StringJoiner("\t");
      for (int i = 1; i <= columns; i++) {
        line.add(String.valueOf(rows.getObject(i)));
      }
      System.out.println(line);
    }
  }
}
