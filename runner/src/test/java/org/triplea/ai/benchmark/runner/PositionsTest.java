package org.triplea.ai.benchmark.runner;

import static org.assertj.core.api.Assertions.assertThat;

import games.strategy.engine.data.GameData;
import games.strategy.engine.data.Unit;
import java.nio.file.Path;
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
      assertThat(kata.goal()).as(kata.name()).isNotEmpty();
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

  private static KataCatalog catalog(final String answer) {
    return new KataCatalog(
        POSITIONS, new KataParser(AiRegistry.names(), Metrics.ids(), false, answer));
  }

  private static List<Unit> unitsIn(final GameData data, final String territory) {
    return List.copyOf(data.getMap().getTerritoryOrNull(territory).getUnits());
  }
}
