package org.triplea.ai.benchmark.runner;

import games.strategy.engine.GameOverException;
import games.strategy.engine.data.GameData;
import games.strategy.engine.data.GamePlayer;
import games.strategy.engine.data.GameSequence;
import games.strategy.engine.data.GameStep;
import games.strategy.engine.data.Territory;
import games.strategy.engine.data.Unit;
import games.strategy.engine.framework.GameDataManager;
import games.strategy.engine.framework.ServerGame;
import games.strategy.engine.random.PlainRandomSource;
import games.strategy.triplea.Properties;
import games.strategy.triplea.ai.pro.ProData;
import games.strategy.triplea.ai.pro.data.ProBattleResult;
import games.strategy.triplea.ai.pro.logging.ProLogUi;
import games.strategy.triplea.ai.pro.util.ProOddsCalculator;
import games.strategy.triplea.delegate.Matches;
import games.strategy.triplea.delegate.battle.BattleDelegate;
import games.strategy.triplea.delegate.battle.BattleTracker;
import games.strategy.triplea.delegate.battle.IBattle;
import games.strategy.triplea.delegate.battle.MustFightBattle;
import games.strategy.triplea.formatter.MyFormatter;
import games.strategy.triplea.odds.calculator.ConcurrentBattleCalculator;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;

/**
 * Plays the one turn a saved game waits for and saves the game for the client. The AI plays it, or
 * the phases a script leaves out, and makes the choices the other players have during the turn, eg:
 * their casualties.
 */
final class PlayTurn {
  private static final String AI = "Hard Beta";

  /** Whose turn a game waits for, and in which round. */
  record Turn(GamePlayer player, int round) {
    /** The turn of the game's step, or of the first step after it that is a player's and no bid. */
    static Turn next(final GameData data) {
      return from(data.getSequence(), data.getSequence().getStepIndex());
    }

    /**
     * As {@link #next}, but a turn that only has its end left is over: the client autosaves there.
     */
    static Turn toPlay(final GameData data) {
      final GameSequence sequence = data.getSequence();
      return from(sequence, sequence.getStepIndex() + (atEndOfTurn(data) ? 1 : 0));
    }

    private static Turn from(final GameSequence sequence, final int first) {
      for (int i = first; i < 2 * sequence.size(); i++) {
        final GameStep step = sequence.getStep(i % sequence.size());
        if (step.getPlayerId() != null && !StartPosition.isBidStep(step.getName())) {
          return new Turn(step.getPlayerId(), sequence.getRound() + i / sequence.size());
        }
      }
      throw new IllegalArgumentException("No player has a turn in this game");
    }
  }

  /**
   * What happened.
   *
   * @param actions what each scripted action did
   * @param odds the chances of each battle by its territory, before any was fought
   * @param aiLog what the AI logged, with a line where each step starts
   */
  record Result(
      GameData data,
      Turn turn,
      List<String> actions,
      Map<String, String> odds,
      List<String> aiLog) {
    boolean refused() {
      return actions.stream().anyMatch(action -> action.contains(ScriptedAi.FAILED));
    }
  }

  private PlayTurn() {}

  static GameData load(final Path save) {
    return GameDataManager.loadGame(save)
        .orElseThrow(() -> new IllegalArgumentException("Cannot load " + save));
  }

  /**
   * Plays the turn and prints it. Writes it to {@code to}, with the AI's log next to it, unless
   * that is null (a dry run) or the engine refused something in the script and {@code force} is
   * off; false if so.
   */
  static boolean run(
      final Path save, @Nullable final Path to, @Nullable final Path script, final boolean force)
      throws IOException {
    if (to != null && Files.exists(to) && (!force || Files.isSameFile(save, to))) {
      throw new IllegalArgumentException("Already exists, name another file: " + to);
    }
    // The same save rolls the same dice each time, so playing it again isn't a second roll, and two
    // builds have the same luck until their battles differ. A dry run rolls others, so it doesn't
    // show them.
    final var dice =
        to == null
            ? new PlainRandomSource()
            : new PlainRandomSource(Arrays.hashCode(Files.readAllBytes(save)));
    final Result result =
        play(load(save), script == null ? new KataScript() : KataScript.read(script), dice);
    System.out.printf(
        "TURN %s, round %d%n", result.turn().player().getName(), result.turn().round());
    result.actions().forEach(System.out::println);
    if (to != null && result.refused() && !force) {
      result.odds().forEach((place, odds) -> System.out.println("attack " + place + ": " + odds));
      System.out.println("\nREFUSED, nothing written: fix the FAILED lines, or pass force=true");
      return false;
    }
    if (to == null) {
      System.out.println("DRY RUN, with dice of its own");
    }
    SaveSummary.account(result).forEach(System.out::println);
    if (to != null) {
      Files.createDirectories(to.toAbsolutePath().getParent());
      GameDataManager.saveGame(Files.newOutputStream(to), result.data());
      Files.write(Path.of(to + ".log"), result.aiLog());
      System.out.println("\nSAVED " + to + " and the AI's reasons in " + to + ".log");
    }
    return true;
  }

  private static boolean atEndOfTurn(final GameData data) {
    return GameStep.isEndTurnStepName(data.getSequence().getStep().getName());
  }

  /** Plays the turn, up to the first step that isn't the player's. */
  static Result play(final GameData data, final KataScript script, final PlainRandomSource dice) {
    final List<String> unknown = script.unknownNames(data);
    if (!unknown.isEmpty()) {
      throw new IllegalArgumentException("Not on this map: " + unknown);
    }
    final Turn turn = Turn.toPlay(data);
    // The save keeps who plays whom, which is what the client selects when it opens it.
    final Map<GamePlayer, String> playedBy = new HashMap<>();
    data.getPlayerList().getPlayers().forEach(p -> playedBy.put(p, p.getWhoAmI()));
    final List<ScriptedAi> scripted = new ArrayList<>();
    final Map<String, String> odds = new LinkedHashMap<>();
    // The AI also logs from its calculator threads
    final List<String> aiLog = Collections.synchronizedList(new ArrayList<>());
    ProLogUi.setLogSink(aiLog::add);
    aiLog.add(header(data));
    final var ai = AiRegistry.type(AI);
    // Also plays the step that a save from the middle of a game stands at.
    final ServerGame game =
        HeadlessEngine.newGame(
            data,
            List.of(),
            ai,
            ai,
            Map.of(
                turn.player().getName(),
                AiRegistry.scripted(AI, Map.of(turn.round(), script), scripted::add)),
            dice);
    try {
      if (atEndOfTurn(data)) {
        game.runNextStep();
      }
      while (!game.isGameOver() && Turn.next(data).equals(turn)) {
        if (GameStep.isBattleStepName(data.getSequence().getStep().getName())) {
          odds.putAll(odds(data, turn.player()));
        }
        aiLog.add(header(data));
        game.runNextStep();
      }
    } catch (final GameOverException e) {
      // The engine signals some game ends by throwing; the save then holds the finished game.
    }
    if (!game.isGameOver()) {
      game.stopGame();
    }
    ProLogUi.setLogSink(null);
    playedBy.forEach(GamePlayer::setWhoAmI);
    return new Result(data, turn, scripted.get(0).log(), odds, List.copyOf(aiLog));
  }

  private static String header(final GameData data) {
    return "=== " + data.getSequence().getStep().getName();
  }

  /** The chances of each battle the player is about to fight, if fought to the end. */
  private static Map<String, String> odds(final GameData data, final GamePlayer player) {
    final var proData = new ProData();
    // The calculator never calls back into the AI, so no live ProAi is needed.
    proData.initializeSimulation(null, data, player);
    final var simulator = new ConcurrentBattleCalculator();
    simulator.setGameData(data).join();
    final var calculator = new ProOddsCalculator(simulator);
    final BattleTracker tracker = data.getBattleDelegate().getBattleTracker();
    final Set<Unit> bombarding = new HashSet<>();
    final Map<String, String> odds = new LinkedHashMap<>();
    for (final Territory place : tracker.getPendingBattleSitesWithBombing()) {
      odds.put(
          "raid on " + place.getName(),
          units(tracker.getPendingBombingBattle(place).getAttackingUnits()));
    }
    for (final Territory place : tracker.getPendingBattleSitesWithoutBombing()) {
      final IBattle battle = tracker.getPendingNonBombingBattle(place);
      final List<Unit> ships = bombardment(battle, tracker, bombarding);
      final List<Unit> defenders = place.getUnitCollection().getMatches(Matches.enemyUnit(player));
      final ProBattleResult result =
          calculator.calculateBattleResults(
              proData, place, battle.getAttackingUnits(), defenders, ships);
      odds.put(
          place.getName(),
          String.format(
              "%.0f%% win, TUV swing %+.1f; %s%s against %s",
              result.getWinPercentage(),
              result.getTuvSwing(),
              units(battle.getAttackingUnits()),
              ships.isEmpty() ? "" : " and the guns of " + units(ships),
              units(defenders)));
    }
    simulator.setGameData(null);
    return odds;
  }

  /**
   * The ships that can support a landing, which the engine only adds once the battles start. Each
   * ship supports one battle; {@code taken} collects them. shortcut: the first battle listed gets
   * the ships, where the AI may pick another, if one sea zone feeds two landings.
   */
  private static List<Unit> bombardment(
      final IBattle battle, final BattleTracker tracker, final Set<Unit> taken) {
    if (!battle.isAmphibious() || !(battle instanceof MustFightBattle landing)) {
      return List.of();
    }
    final long landed =
        battle.getAttackingUnits().stream().filter(Matches.unitWasAmphibious()).count();
    final boolean onePerUnit =
        Properties.getShoreBombardPerGroundUnitRestricted(
            battle.getTerritory().getData().getProperties());
    return landing.getAttackingFrom().stream()
        .filter(from -> from.isWater() && !tracker.hasPendingNonBombingBattle(from))
        .flatMap(from -> BattleDelegate.getShipsThatCanBombard(from, battle.getAttacker()).stream())
        .filter(taken::add)
        .limit(onePerUnit ? landed : Long.MAX_VALUE)
        .toList();
  }

  private static String units(final Collection<Unit> units) {
    return MyFormatter.unitsToTextNoOwner(units);
  }
}
