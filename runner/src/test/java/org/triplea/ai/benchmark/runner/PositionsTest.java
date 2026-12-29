package org.triplea.ai.benchmark.runner;

import static org.assertj.core.api.Assertions.assertThat;

import games.strategy.engine.data.GameData;
import games.strategy.engine.data.GamePlayer;
import games.strategy.engine.data.GameStep;
import games.strategy.engine.data.Unit;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.triplea.ai.benchmark.metrics.Metrics;

/** Loads the hand-made positions on the real maps, so a typo in one fails here and not in a run. */
class PositionsTest {
  private static final Path POSITIONS = Path.of("../positions").toAbsolutePath().normalize();

  static final GameDriver.TurnListener NO_LISTENER =
      new GameDriver.TurnListener() {
        @Override
        public void onSnapshot(
            final GameData data,
            final int round,
            final GamePlayer player,
            final int turnIndex,
            final boolean last) {}

        @Override
        public void onStep(final GameData data, final int round, final GameStep step) {}
      };

  @BeforeAll
  static void startEngine() throws Exception {
    HeadlessEngine.bootstrap();
  }

  @ParameterizedTest
  @ValueSource(strings = {"good", "bad"})
  void everyPositionLoadsWithItsGoalAndAnswers(final String answer) {
    final List<Kata> positions = catalog(answer).all();

    assertThat(positions).isNotEmpty();
    for (final Kata kata : positions) {
      final GameData data = HeadlessEngine.load(kata);
      assertThat(kata.minTuvSwing() != null || !kata.maxLost().isEmpty() || !kata.goal().isEmpty())
          .as(kata.name())
          .isTrue();
      Goal.check(kata, data);
      for (final Kata.Script script : kata.scripts()) {
        assertThat(KataScript.read(script.file()).unknownNames(data))
            .as(script.file().toString())
            .isEmpty();
      }
    }
  }

  @Test
  void aPositionChangesOnlyWhatItNamesAndStartsAtItsPlayersTurn() {
    final Kata kata = catalog("").named("tokyo-loaded-fleet");
    final GameData data = HeadlessEngine.load(kata);
    final var ai = AiRegistry.type("Hard");
    final var game = HeadlessEngine.newGame(data, List.of(), ai, ai, Map.of());
    final int kwantung = unitsIn(data, "Kwantung").size();

    StartPosition.of(kata.start().position()).apply(game);

    assertThat(unitsIn(data, "60 Sea Zone")).isEmpty();
    assertThat(unitsIn(data, "57 Sea Zone").stream().filter(u -> u.getTransportedBy() != null))
        .hasSize(4);
    assertThat(unitsIn(data, "Kwantung")).hasSize(kwantung);
    assertThat(data.getSequence().getStep().getPlayerId().getName()).isEqualTo("Japanese");
    assertThat(Goal.met(kata.goal(), data)).isTrue();
    assertThat(Goal.met(Map.of("Americans", List.of("Japan")), data)).isFalse();
    game.stopGame();
  }

  @Test
  void aClearBoardHoldsOnlyWhatThePositionNames() {
    final Kata kata = catalog("").named("fighters-hold-the-west");
    final GameData data = HeadlessEngine.load(kata);
    final var ai = AiRegistry.type("Hard");
    final var game = HeadlessEngine.newGame(data, List.of(), ai, ai, Map.of());

    StartPosition.of(kata.start().position()).apply(game);

    assertThat(unitsIn(data, "Western Europe")).hasSize(1);
    assertThat(unitsIn(data, "Norway")).isEmpty();
    assertThat(data.getMap().getTerritoryOrNull("Norway").getOwner().getName())
        .isEqualTo("Germans");
    game.stopGame();
  }

  @Test
  void aScriptLandsUnitsFromTheSea() {
    final Kata kata = catalog("good").named("land-from-sea");
    final GameData data = HeadlessEngine.load(kata);
    final List<ScriptedAi> scripted = new ArrayList<>();
    final var hard = AiRegistry.type("Hard");
    final var good = Map.of(1, KataScript.read(kata.scripts().get(0).file()));
    final var game =
        HeadlessEngine.newGame(
            data,
            List.of(),
            hard,
            hard,
            Map.of("Americans", AiRegistry.scripted("Hard", good, scripted::add)));
    StartPosition.of(kata.start().position()).apply(game);

    GameDriver.play(game, 1, Duration.ofMinutes(2), "Americans", NO_LISTENER);

    assertThat(scripted.get(0).log()).hasSize(1).noneMatch(line -> line.contains("FAILED"));
  }

  private static KataCatalog catalog(final String answer) {
    return new KataCatalog(
        POSITIONS, new KataParser(AiRegistry.names(), Metrics.ids(), false, answer));
  }

  private static List<Unit> unitsIn(final GameData data, final String territory) {
    return List.copyOf(data.getMap().getTerritoryOrNull(territory).getUnits());
  }
}
