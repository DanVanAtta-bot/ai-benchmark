package org.triplea.ai.benchmark.runner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import games.strategy.engine.data.GameData;
import games.strategy.engine.data.Territory;
import games.strategy.engine.framework.GameDataManager;
import games.strategy.engine.random.PlainRandomSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.triplea.ai.benchmark.metrics.Metrics;

/** Plays the first turns of WW2v3 1941, whose order is Germans, Russians, Japanese. */
class PlayTurnTest {
  /** Every phase scripted, so the AI has nothing to think about. */
  private static final String TAKE_EAST_POLAND =
      """
      {"purchase": {"infantry": 1},
       "combatMoves": [{"from": "Poland", "to": "East Poland",
                        "units": {"infantry": 4, "artillery": 1, "armour": 2}}],
       "nonCombatMoves": [],
       "place": [{"territory": "Germany", "units": {"infantry": 1}}]}
      """;

  @TempDir private Path dir;
  private Path start;

  @BeforeAll
  static void startEngine() throws Exception {
    HeadlessEngine.bootstrap();
  }

  @BeforeEach
  void saveTheStart() throws Exception {
    final Kata kata =
        new KataCatalog(
                Path.of("../kata").toAbsolutePath().normalize(),
                new KataParser(AiRegistry.names(), Metrics.ids(), false, ""))
            .named("ww2v3-1941");
    final GameData data = HeadlessEngine.load(kata);
    data.getPlayerList().getPlayerId("Germans").setWhoAmI("AI:Hard (AI)");
    data.getPlayerList().getPlayerId("Russians").setWhoAmI("Human:Human");
    start = dir.resolve("start.tsvg");
    GameDataManager.saveGame(Files.newOutputStream(start), data);
  }

  @Test
  void playsOneTurnAndSavesTheGameWithItsPlayersAndHistory() throws Exception {
    final Path after = dir.resolve("after.tsvg");

    assertThat(PlayTurn.run(start, after, script(TAKE_EAST_POLAND), false)).isTrue();

    assertThat(dir.resolve("after.tsvg.log")).content().contains("=== germanCombatMove");
    final GameData data = PlayTurn.load(after);
    assertThat(PlayTurn.Turn.next(data).player().getName()).isEqualTo("Russians");
    assertThat(data.getSequence().getStep().getName()).isEqualTo("russianTech");
    assertThat(data.getPlayerList().getPlayerId("Germans").getWhoAmI()).isEqualTo("AI:Hard (AI)");
    assertThat(data.getPlayerList().getPlayerId("Russians").getWhoAmI()).isEqualTo("Human:Human");
    assertThat(SaveSummary.of(data))
        .anyMatch(line -> line.endsWith(" moved from Poland to East Poland"))
        .contains("  Battle in East Poland")
        .doesNotContain("Round 1, Germans, Research Technology")
        .noneMatch(line -> line.startsWith("Round 1, Russians"));
  }

  @Test
  void aSaveFromTheMiddleOfAGamePlaysOnAndShowsWhatHappenedSince() throws Exception {
    final Path germans = dir.resolve("germans.tsvg");
    PlayTurn.run(start, germans, script(TAKE_EAST_POLAND), false);
    final String idle =
        "{\"purchase\": {\"infantry\": 1}, \"combatMoves\": [], \"nonCombatMoves\": []}";
    final Path russians = dir.resolve("russians.tsvg");

    assertThat(PlayTurn.run(germans, russians, script(idle), false)).isTrue();

    final GameData data = PlayTurn.load(russians);
    assertThat(PlayTurn.Turn.next(data).player().getName()).isEqualTo("Japanese");
    assertThat(SaveSummary.sinceLastTurn(data, data.getPlayerList().getPlayerId("Germans")))
        .contains("Round 1, Russians, Purchase Units")
        .noneMatch(line -> line.startsWith("Round 1, Germans"));
  }

  @Test
  void aSaveFromTheEndOfATurnPlaysTheNextPlayersTurn() throws Exception {
    final GameData data = PlayTurn.load(start);
    while (!data.getSequence().getStep().getName().equals("germanEndTurn")) {
      data.getSequence().next();
    }
    final String idle =
        "{\"purchase\": {\"infantry\": 1}, \"combatMoves\": [], \"nonCombatMoves\": []}";

    final PlayTurn.Result result =
        PlayTurn.play(data, KataScript.read(script(idle)), new PlainRandomSource(1));

    assertThat(result.turn().player().getName()).isEqualTo("Russians");
    assertThat(PlayTurn.Turn.next(data).player().getName()).isEqualTo("Japanese");
  }

  @Test
  void aRefusedMoveWritesNothingUnlessForced() throws Exception {
    final Path after = dir.resolve("after.tsvg");
    final Path script =
        script(TAKE_EAST_POLAND.replace("\"to\": \"East Poland\"", "\"to\": \"Urals\""));

    assertThat(PlayTurn.run(start, after, script, false)).isFalse();
    assertThat(after).doesNotExist();

    assertThat(PlayTurn.run(start, after, script, true)).isTrue();
    assertThat(after).exists();
  }

  @Test
  void movingFewerUnitsThanAskedCountsAsRefused() throws Exception {
    final Path script = script(TAKE_EAST_POLAND.replace("\"armour\": 2", "\"armour\": 3"));

    final PlayTurn.Result result =
        PlayTurn.play(PlayTurn.load(start), KataScript.read(script), new PlainRandomSource(1));

    assertThat(result.refused()).isTrue();
    assertThat(result.actions())
        .anyMatch(line -> line.endsWith("FAILED: done with only 2 of 3 armour"));
    assertThat(result.odds()).containsOnlyKeys("East Poland");
  }

  @Test
  void comparesTwoPlaysOfTheSameTurn() throws Exception {
    final Path all = dir.resolve("all.tsvg");
    final Path again = dir.resolve("again.tsvg");
    final Path fewer = dir.resolve("fewer.tsvg");
    PlayTurn.run(start, all, script(TAKE_EAST_POLAND), false);
    PlayTurn.run(start, again, script(TAKE_EAST_POLAND), false);
    PlayTurn.run(
        start, fewer, script(TAKE_EAST_POLAND.replace("\"armour\": 2", "\"armour\": 1")), false);

    assertThat(SaveSummary.compare(PlayTurn.load(all), PlayTurn.load(again)))
        .as("the same save rolls the same dice")
        .isEmpty();
    assertThat(SaveSummary.compare(PlayTurn.load(all), PlayTurn.load(fewer)))
        .contains(
            "attack move Poland -> East Poland"
                + "\n  1: armour 2, artillery 1, infantry 4"
                + "\n  2: armour 1, artillery 1, infantry 4")
        .noneMatch(line -> line.startsWith("buy") || line.startsWith("place"));
  }

  @Test
  void theAccountTellsTheOddsAndHowEachBattleEnded() throws Exception {
    final PlayTurn.Result result =
        PlayTurn.play(
            PlayTurn.load(start),
            KataScript.read(script(TAKE_EAST_POLAND)),
            new PlainRandomSource(1));

    assertThat(SaveSummary.account(result))
        .contains("buy: 1 infantry", "place Germany: infantry 1")
        .anyMatch(line -> line.matches("battle East Poland: Germans win, .*\\(before: 100% win.*"))
        .anyMatch(line -> line.startsWith("* East Poland 1: "));
  }

  @Test
  void neverOverwritesTheSaveItPlaysFrom() throws Exception {
    final Path script = script(TAKE_EAST_POLAND);

    assertThatThrownBy(() -> PlayTurn.run(start, start, script, false))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void marksTerritoriesNextToAnEnemy() {
    final GameData data = PlayTurn.load(start);

    assertThat(List.of("Poland", "Norway")).allMatch(name -> isNextToEnemy(data, name));
    assertThat(List.of("France", "Urals")).noneMatch(name -> isNextToEnemy(data, name));
  }

  private static boolean isNextToEnemy(final GameData data, final String name) {
    final Territory territory = data.getMap().getTerritoryOrNull(name);
    return SaveSummary.isNextToEnemy(territory, territory.getOwner());
  }

  private Path script(final String json) throws Exception {
    return Files.writeString(dir.resolve("script.json"), json);
  }
}
