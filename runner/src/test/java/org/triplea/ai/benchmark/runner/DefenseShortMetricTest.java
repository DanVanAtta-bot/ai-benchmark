package org.triplea.ai.benchmark.runner;

import static org.assertj.core.api.Assertions.assertThat;

import games.strategy.engine.data.CompositeChange;
import games.strategy.engine.data.GameData;
import games.strategy.engine.data.GamePlayer;
import games.strategy.engine.data.Territory;
import games.strategy.engine.data.changefactory.ChangeFactory;
import games.strategy.engine.data.gameparser.GameParser;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.triplea.ai.benchmark.metrics.Metrics;

/**
 * Germans in East Poland against Russia on the WW2v3 1941 map, with every other unit taken off. An
 * infantry has a defense strength of 4 (two for its hit point, 2 power) for 3 PUs.
 */
class DefenseShortMetricTest {
  private static final Path MAP = Path.of("../kata/ww2v3-1941/WW2v3-1941.xml");

  private GameData data;

  @BeforeAll
  static void startEngine() throws Exception {
    HeadlessEngine.bootstrap();
  }

  @BeforeEach
  void emptyBoard() {
    data = GameParser.parse(MAP.toAbsolutePath().normalize(), false).orElseThrow();
    final var change = new CompositeChange();
    for (final Territory t : data.getMap().getTerritories()) {
      change.add(ChangeFactory.removeUnits(t, List.copyOf(t.getUnits())));
    }
    for (final String name : List.of("Baltic States", "Ukraine", "Belorussia")) {
      change.add(ChangeFactory.changeOwner(territory(name), player("Russians")));
    }
    change.add(ChangeFactory.changeOwner(territory("East Poland"), player("Germans")));
    data.performChange(change);
  }

  @Test
  void nothingIsShortWithoutAnEnemyInReach() {
    assertThat(shortOnRussia()).isZero();
  }

  @Test
  void aTankAsksForMoreThanAnInfantryBecauseItReachesMore() {
    put("East Poland", "Germans", "infantry", 1);
    final double infantry = shortOnRussia();

    emptyBoard();
    put("East Poland", "Germans", "armour", 1);

    // An infantry's attack strength is 3 and a tank's 5, so on equal reach the ratio would be 5/3.
    assertThat(infantry).isPositive();
    assertThat(shortOnRussia()).isGreaterThan(infantry * 5 / 3);
  }

  @Test
  void defendersCoverTheNeed() {
    put("East Poland", "Germans", "infantry", 2);
    assertThat(shortOnRussia()).isPositive();

    for (final String name : List.of("Baltic States", "Ukraine", "Belorussia", "Eastern Ukraine")) {
      put(name, "Russians", "infantry", 5);
    }

    assertThat(shortOnRussia()).isZero();
  }

  @Test
  void aTerritoryAsksForLessWhenItCanBeRetaken() {
    put("East Poland", "Germans", "infantry", 20);
    final double lost = shortOnRussia();

    // Next to Baltic States and Belorussia, but not to Ukraine or East Poland.
    put("Karelia S.S.R.", "Russians", "armour", 60);

    // Both are worth 1 PU: 2 PUs of swing for one round instead of three.
    assertThat(lost - shortOnRussia()).isEqualTo(2 * (3 * 2 - 2));
  }

  @Test
  void aSecondPowerInReachAddsNothing() {
    put("East Poland", "Germans", "infantry", 4);
    final double alone = shortOnRussia();

    put("East Poland", "Italians", "infantry", 3);

    assertThat(shortOnRussia()).isEqualTo(alone);
  }

  @Test
  void aCapitalAsksForAllItNeeds() {
    data.performChange(ChangeFactory.changeOwner(territory("Belorussia"), player("Germans")));
    put("Belorussia", "Germans", "infantry", 40);
    final double forty = shortOnRussia();

    put("Belorussia", "Germans", "infantry", 40);

    // Every other territory is at its limit; an attack strength of 3 each costs 0.75 PUs a point.
    assertThat(shortOnRussia() - forty).isEqualTo(40 * 3 * 0.75);
  }

  @Test
  void landThreatenedIsFirepowerTimesProduction() {
    put("East Poland", "Germans", "infantry", 6);

    // One expected hit a round on Baltic States, Belorussia and Eastern Ukraine, worth 1 each, and
    // on Ukraine, worth 2.
    assertThat(landThreatenedOnRussia()).isEqualTo(5);
  }

  @Test
  void shipsAddNothingToLandThreatened() {
    put("East Poland", "Germans", "infantry", 6);
    final double alone = landThreatenedOnRussia();

    put("5 Sea Zone", "Germans", "cruiser", 3);

    assertThat(landThreatenedOnRussia()).isEqualTo(alone);
  }

  private double landThreatenedOnRussia() {
    return Metrics.byId("land_threatened").value(data, List.of(player("Russians")));
  }

  private double shortOnRussia() {
    return Metrics.byId("defense_short_land").value(data, List.of(player("Russians")));
  }

  private void put(final String territory, final String owner, final String type, final int n) {
    final var units = data.getUnitTypeList().getUnitTypeOrThrow(type).create(n, player(owner));
    data.performChange(ChangeFactory.addUnits(territory(territory), units));
    // The reach model is cached per step.
    data.getSequence().next();
  }

  private GamePlayer player(final String name) {
    return data.getPlayerList().getPlayerId(name);
  }

  private Territory territory(final String name) {
    return data.getMap().getTerritoryOrNull(name);
  }
}
