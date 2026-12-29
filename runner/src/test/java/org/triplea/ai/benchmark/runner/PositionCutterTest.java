package org.triplea.ai.benchmark.runner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.google.gson.JsonObject;
import games.strategy.engine.data.GameData;
import games.strategy.engine.data.Territory;
import games.strategy.engine.data.Unit;
import games.strategy.engine.framework.ServerGame;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.triplea.ai.benchmark.metrics.Metrics;

class PositionCutterTest {
  private static final List<String> TURN_ORDER = List.of("Germans", "Japanese", "Americans");
  private static final PositionCutter.Turn AMERICANS_ROUND_5 =
      new PositionCutter.Turn(Path.of("game.tsvg"), 5, "Americans", "");

  @TempDir private Path dir;

  @BeforeAll
  static void startEngine() throws Exception {
    HeadlessEngine.bootstrap();
  }

  @Test
  void removesAllButTheTwoRegionsThatMatterInFewTries() {
    final List<Integer> regions = IntStream.range(0, 32).boxed().toList();
    final Set<Integer> cause = Set.of(20, 29);
    final List<Set<Integer>> tries = new ArrayList<>();

    final Set<Integer> removed =
        PositionCutter.removeAll(
            regions,
            Set.of(),
            new HashSet<>(),
            tried -> {
              tries.add(tried);
              return cause.stream().noneMatch(tried::contains);
            });

    assertThat(regions)
        .filteredOn(region -> !removed.contains(region))
        .containsOnlyOnceElementsOf(cause);
    assertThat(tries).as("one by one would take 32").hasSizeLessThan(20).doesNotHaveDuplicates();
  }

  @Test
  void regionsCoverTheBoardBeyondThePlaceFarthestFirst() {
    final GameData data = HeadlessEngine.load(kata("fighters-stay-with-the-landing"));
    final Territory place = data.getMap().getTerritoryOrThrow("France");
    final Set<String> near = names(data.getMap().getNeighbors(place));
    near.add("France");
    final Set<String> all = names(data.getMap().getTerritories());
    final Set<String> removable = new HashSet<>(all);
    removable.remove("Japan");

    final List<Set<String>> regions = PositionCutter.regions(data.getMap(), place, removable);

    final List<String> covered = regions.stream().flatMap(Set::stream).toList();
    assertThat(covered)
        .doesNotHaveDuplicates()
        .doesNotContain("Japan")
        .doesNotContainAnyElementsOf(near);
    assertThat(covered.size()).isEqualTo(all.size() - near.size() - 1);
    final List<Integer> nearestOfEach =
        regions.stream()
            .map(
                region ->
                    region.stream()
                        .mapToInt(
                            name ->
                                data.getMap()
                                    .getDistance(place, data.getMap().getTerritoryOrThrow(name)))
                        .min()
                        .orElseThrow())
            .toList();
    assertThat(nearestOfEach.get(0)).isGreaterThan(nearestOfEach.get(regions.size() - 1));
    assertThat(nearestOfEach.get(regions.size() - 1)).isEqualTo(2);
  }

  @Test
  void anEmptiedCapitalKeepsItsFactoryAndInfantryOnly() {
    final GameData data = HeadlessEngine.load(kata("tokyo-loaded-fleet"));

    assertThat(typesStaying(data, "Japan"))
        .contains("factory", "infantry")
        .doesNotContain("fighter");
    assertThat(typesStaying(data, "Kwantung")).isEmpty();
    assertThat(typesStaying(data, "60 Sea Zone")).isEmpty();
  }

  @Test
  void theBlunderIsTheEnemysAnswerAndNotTheBattleBefore() {
    final var own = battle(5, "Americans");
    final var answer = battle(6, "Japanese");

    assertThat(
            PositionCutter.blunder(
                List.of(own, answer), AMERICANS_ROUND_5, TURN_ORDER, b -> !b.contains(answer)))
        .isSameAs(answer);
  }

  @Test
  void aBattleAfterThePlayersNextTurnIsAnotherTurnsMistake() {
    for (final var later : List.of(battle(6, "Americans"), battle(7, "Germans"))) {
      assertThatThrownBy(
              () ->
                  PositionCutter.blunder(
                      List.of(later), AMERICANS_ROUND_5, TURN_ORDER, b -> b.isEmpty()))
          .hasMessageContaining("another turn");
    }
  }

  @Test
  void aCutStaysWhileTheBlunderIsAtMostAFifthRarer() {
    assertThat(PositionCutter.needed(new PositionCutter.Tally(20, 20, 1))).isEqualTo(16);
    assertThat(PositionCutter.needed(new PositionCutter.Tally(20, 10, 1))).isEqualTo(6);
  }

  @Test
  void aTurnStartReadFromTheHistoryAndRebuiltIsTheSameBoard() throws Exception {
    final Kata kata = kata("tokyo-loaded-fleet");
    final ServerGame played = game(kata);
    StartPosition.of(kata.start().position()).apply(played);
    final JsonObject atStart = board(played.getData());
    GameDriver.play(played, 1, Duration.ofMinutes(2), "Japanese", PositionsTest.NO_LISTENER);
    final GameData data = played.getData();
    assertThat(board(data)).isNotEqualTo(atStart);

    data.getHistory().enableSeeking(null);
    data.getHistory().gotoStartOfNode(PositionCutter.turnStart(data, 1, "Japanese"));
    assertThat(board(data)).isEqualTo(atStart);

    final Path file = dir.resolve("position.jsonl");
    Files.writeString(file, StartPosition.export(data, 1, "Japanese", board(data)));
    final ServerGame rebuilt = game(kata);
    assertThat(StartPosition.read(new Kata.Human(file, 1, "Japanese")).apply(rebuilt)).isEmpty();
    assertThat(board(rebuilt.getData())).isEqualTo(atStart);
    rebuilt.stopGame();
  }

  private static ServerGame game(final Kata kata) {
    final var hard = AiRegistry.type("Hard");
    return HeadlessEngine.newGame(HeadlessEngine.load(kata), List.of(), hard, hard, Map.of());
  }

  private static JsonObject board(final GameData data) {
    final JsonObject board = new JsonObject();
    data.getMap()
        .getTerritories()
        .forEach(t -> board.add(t.getName(), StartPosition.entry(t, unit -> true)));
    data.getPlayerList().forEach(p -> board.add("@" + p.getName(), StartPosition.entry(p)));
    return board;
  }

  private static Set<String> typesStaying(final GameData data, final String name) {
    final Territory territory = data.getMap().getTerritoryOrThrow(name);
    return territory.getUnitCollection().getMatches(PositionCutter.stays(territory)).stream()
        .map(Unit::getType)
        .map(type -> type.getName())
        .collect(Collectors.toSet());
  }

  private static Set<String> names(final Iterable<Territory> territories) {
    final Set<String> names = new HashSet<>();
    territories.forEach(t -> names.add(t.getName()));
    return names;
  }

  private static Map<String, Object> battle(final int round, final String attacker) {
    return Map.of("round", round, "attacker", attacker);
  }

  private static Kata kata(final String name) {
    return new KataCatalog(
            Path.of("../positions").toAbsolutePath().normalize(),
            new KataParser(AiRegistry.names(), Metrics.ids()))
        .named(name);
  }
}
