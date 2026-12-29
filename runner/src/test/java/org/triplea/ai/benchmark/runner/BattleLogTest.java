package org.triplea.ai.benchmark.runner;

import static org.assertj.core.api.Assertions.assertThat;

import games.strategy.engine.data.GameData;
import games.strategy.engine.framework.GameDataManager;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.triplea.ai.benchmark.metrics.Metrics;

/** Plays the scripted capture of Berlin, whose one infantry can't hold, and reads its save. */
class BattleLogTest {
  @TempDir private Path dir;

  /** Counted before the first move, as the runner does. */
  private int eventsAtStart;

  @BeforeAll
  static void startEngine() throws Exception {
    HeadlessEngine.bootstrap();
  }

  @Test
  @SuppressWarnings("unchecked")
  void readsWhatABattleCostBothSidesFromTheSave() throws Exception {
    final Path save = playRussiaTakesBerlin();

    final List<Map<String, Object>> battles = BattleLog.read(save, "Axis", eventsAtStart);

    assertThat(battles).hasSize(1);
    final Map<String, Object> battle = battles.get(0);
    assertThat(battle)
        .containsEntry("round", 1)
        .containsEntry("place", "Germany")
        .containsEntry("water", false)
        .containsEntry("attacker", "Russians")
        .containsEntry("seat_attacks", false);
    // The captured factory and AA gun are not lost units.
    assertThat((Map<String, Object>) battle.get("seat"))
        .containsEntry("lost_tuv", 3)
        .containsEntry("lost", Map.of("Germans", Map.of("infantry", 1)))
        .containsEntry("power", "Germans")
        .containsEntry("power_moved", false)
        .containsEntry("capital_falls", 1);
    assertThat(
            (Map<String, Object>) BattleLog.read(save, "Allies", eventsAtStart).get(0).get("enemy"))
        .as("the same battle from the other seat")
        .isEqualTo(battle.get("seat"));
    assertThat(Goal.seatLost(battles, "infantry")).isEqualTo(1);
    assertThat(Goal.seatLost(battles, "armour")).isZero();
    // Berlin's one infantry, less what the Russians lost to it.
    final int russiansLost = (Integer) ((Map<String, Object>) battle.get("enemy")).get("lost_tuv");
    assertThat(Goal.tuvSwing(battles)).isEqualTo(russiansLost - 3);
    assertThat(Goal.tuvSwing(BattleLog.read(save, "Allies", eventsAtStart)))
        .isEqualTo(3 - russiansLost);
  }

  @Test
  void leavesOutWhatHappenedBeforeTheKata() throws Exception {
    final Path save = playRussiaTakesBerlin();
    final GameData later = GameDataManager.loadGame(save).orElseThrow();

    assertThat(BattleLog.read(save, "Axis", BattleLog.countEvents(later))).isEmpty();
  }

  private Path playRussiaTakesBerlin() throws Exception {
    final Kata kata =
        new KataCatalog(
                Path.of("../positions").toAbsolutePath().normalize(),
                new KataParser(AiRegistry.names(), Metrics.ids(), false, "good"))
            .named("walk-into-berlin");
    final GameData data = HeadlessEngine.load(kata);
    eventsAtStart = BattleLog.countEvents(data);
    final var hard = AiRegistry.type("Hard");
    final var script = Map.of(1, KataScript.read(kata.scripts().get(0).file()));
    final var russians = AiRegistry.scripted("Hard", script, ai -> {});
    final var game =
        HeadlessEngine.newGame(data, List.of(), hard, hard, Map.of("Russians", russians));
    StartPosition.of(kata.start().position()).apply(game);
    GameDriver.play(game, 1, Duration.ofMinutes(2), "Russians", PositionsTest.NO_LISTENER);
    final Path save = dir.resolve("game.tsvg");
    GameDataManager.saveGame(Files.newOutputStream(save), data);
    return save;
  }
}
