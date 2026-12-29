# AI benchmark

Needs `triplea-game/triplea` cloned next to this repo (`../triplea`, or another clone named with
`triplea=<dir>`); the build pulls the engine and AI from it as a Gradle composite build, and run
records name that clone's commit.

Plays a TripleA AI over a set of scenarios ("kata"), seat by seat, and
records game state at the end of every player turn. Comparing runs is the
tabulator's job: the scorecard sets any number of run folders side by side,
each kata seat a box score, each metric an inning, each run a team. Every run plays
against the same frozen AI, `Hard 16`, and is compared with a stored run of that AI
against itself. `CLAUDE.md` says how to judge the result.

## Run

From this folder (overrides go before the recipe):

```
just run                          # Hard Beta on every kata
just ai=Hard kata='big_*' run     # another AI, a kata glob
just kata=_pipeline run           # the pipeline check on a tiny map
just workers=8 run                # 8 games at once (default: half the cores, capped by free memory)
just minutes=60 run               # no new pair after 60 min (default 20; 0: none)
just thorough=true minutes=120 run  # play each kata's thorough_rounds instead of rounds
just baseline=<run dir> run       # stop each kata early once it clearly differs from a stored run
just freeze [name]                # freeze the runner and engine as built now (default name: the commit)
just build=<name> run             # play a frozen build while the source tree changes
just triplea=<dir> freeze [name]  # freeze from another triplea clone, eg a commit checked out apart
just list                         # kata found and their limits
just tabulate <run dir>...        # compare runs from raw data; others are diffs from the first
just compare <rev>...             # freeze and play each triplea rev in turn, then tabulate them
just compare origin/main pr/15228 # a PR's head against main (both fetched from origin)
just standings                    # every stored run against Hard 16, compared with hard-16
just db "select * from runs"      # load every run into build/benchmarks.db, and query it
```

`compare` clones each rev of `triplea` under `build/clones/<sha7>/` and freezes it as
`<sha7>-<runner tree>-<hard16 tree>`, reusing either when it exists, so a changed runner gets a new build; the
other overrides apply to every run. It fetches `origin/<branch>` and `pr/<n>` first; a local branch
is played as it stands, so a stale `main` counts newer commits of main as the PR's. It prints a
`NOTE` when a rev lacks commits of the first one, since the difference then includes theirs.

A rev before triplea #15230 (dd8130fef9) won't freeze with this runner. For those, use the one in
da7df87, which is not on main: `git fetch https://github.com/triplea-game/ai-benchmark pull/1/head`,
then `git checkout da7df87`. A rev before #15225 (0408bdc8a2) also needs #15225 cherry-picked onto
it, for the replay seams.

Runs on one box take turns: `run` and `compare` hold `build/.run.lock` from start to end, so a
second one prints `WAITING` and starts when the first ends.

AIs: `Hard`, `Hard Beta`, `Hard 16`, `Fast`, `Easy` (see `AiRegistry`). `Hard 16` is the Pro AI of
triplea 2026-06.16.15634, the first version 16 release, on the current engine: the `hard16` module
holds its code, changed only where the engine's own API moved. Don't fix or tune it. Kata whose folder
starts with `_` are internal and only run when the glob starts with `_` too.
Each run writes `build/<timestamp>-<ai>-<sha7>/` in this repo (`-dirty` when
the tree had uncommitted changes; a frozen build names the commit it was frozen from).

A frozen build is a copy of the runner's classpath under `build/builds/<name>/`, so a
long run can play one version of the AI while you edit and rebuild the next. It reads the kata
folder live, and its runs record the commit it was frozen from (`build`, `git_sha`, `git_dirty` in
`run.json`). `build=` runs `java` from the PATH, which must be JDK 25.

## How a kata is played

For each seat (an alliance), the AI under test plays the seat and
`reference_ai` plays everyone else. Games go in pairs, one per seat. Kata take
turns: the next pair goes to the kata furthest from its `min_games`, so each reaches it before any
plays more, up to `max_games`. No pair starts after the run's deadline (`minutes`), nor one whose
kata's games look longer than the time left (`SKIP`: its finished games' average, or how long its
oldest running game has run). A started pair is always finished, so a run ends a little past the
deadline. A kata that didn't reach `min_games` prints `SHORT`. The CPU, not the worker count,
bounds a run: each game's battle calculator already uses several cores. Whatever else the box is
running, no new game starts while free memory is under two workers' heaps or the load average is
over 2 per core (`HOLD`); it starts once a running game ends and there's room.

Each game runs in its own JVM, several at once; a game whose worker fails keeps its log under
`parts/` in the run folder. Runs are compared in the same seat only; maps
aren't balanced, so swapping sides isn't comparable.

At each player-turn end the runner records every metric for the seat, for the
enemy (every player outside the seat's alliance), and the gap between them.
The gap is the signal: +10 PUs for the seat and -10 for the enemy is +20.

## Add a kata

A folder under `kata/` holding a `kata.yaml` and its start file:

```yaml
description: Pipeline check on a tiny map
start:
  map: game.xml             # or  save: position.tsvg
seats: [Axis, Allies]       # alliances; each is benchmarked separately
reference_ai: Hard 16       # default Hard 16
limits:
  rounds: 10                # round cap per game (required)
  thorough_rounds: 30       # default rounds; the cap for thorough=true
  min_games: 2              # default 2; per seat
  max_games: 20             # default 20
  game_timeout_minutes: 30  # default 30
primary_metric: tuv         # default tuv
metrics: [tuv, income]      # default: all registered
props: {Low Luck: true}     # game options by XML name
bid: game.bid.json          # optional fixed bid, see below
scripts:                    # optional scripted turns, see below
  - {player: Germans, round: 1, file: g1.json}
```

`name` defaults to the folder name. Unknown keys, AIs, and metrics are errors.

**Bid.** `bid:` names a JSON file of extra PUs and placed units, applied to the start before round
1 without asking any AI, so every game starts from the same bid. The map's own `<player> bid`
options must be 0. Schema: `{"pus": {"Russians": 3}, "placements": [{"player": "Russians",
"territory": "Caucasus", "unitType": "infantry", "count": 2}]}`, plus free-text `map`, `source`,
`notes`.

**Human start.** `start: {map: game.xml, human: position.jsonl@3@Germans}` rebuilds a human
game's position on the map: Germany's turn start in round 3, with the human game's options, then
the kata's `props`. The file is a forum-save export (one JSON object per line: a `meta` record
with `options`, `position` records with `territories`, `step` records); it needs only the `meta`
line, the `position` line and the `step` line after it, so cut it down. This reaches 1.x-era saves
the current engine can't load; a newer save works as `start: {save: ...}` directly. Not rebuilt:
tech advances, v3 factory damage, per-unit flags. Anything the map lacks is listed in the game's
`human_missing`. `limits.rounds` is a round number, not a count: round 3 to 5 is `rounds: 5`.

**Scripted turns.** `scripts:` plays a player's turn in a round from a JSON file, whichever AI
plays that player (the AI under test on its seat, else the reference AI; Hard or Hard Beta only,
so a script for the other side needs `reference_ai: Hard`).
Use it to set up a situation by playing a known opening, then see what the AI does next. Every
phase is optional and the AI plays any phase left out:

```json
{
  "purchase": {"infantry": 6, "armour": 2},
  "combatMoves": [{"from": "Germany", "to": "Poland", "units": {"armour": 2}}],
  "nonCombatMoves": [{"from": "Germany", "route": ["Germany", "Western Europe"],
                      "units": {"infantry": 2}}],
  "aiFinishesMoves": false,
  "place": [{"territory": "Germany", "units": {"infantry": 6}}]
}
```

A move list replaces the AI's moves for that phase unless `aiFinishesMoves` is true; units the
script doesn't place, the AI places; an unaffordable purchase falls back to the AI's. With a scripted
purchase the player rolls no tech, which would spend the same PUs. Names are
checked against the map before any game starts. What each scripted action did, with `FAILED:` and
the engine's reason when it was refused, is the game's `script_log`.

## Play a game against Hard Beta, turn by turn

A person plays in the TripleA client and saves; the AI's turn is played here, looked at together, and
played again with a changed AI before the game goes on:

```
just show-save game.tsvg                             # whose turn, the board, what happened since
just triplea=<clone> freeze before                   # a build to play with; again after each AI change
just build=before play-turn game.tsvg before.tsvg    # that one turn, by Hard Beta of that build
just why before.tsvg Ukraine                         # the AI's log lines about a territory
just build=after play-turn game.tsvg after.tsvg
just build=after compare-turns before.tsvg after.tsvg   # purchases, moves and battles that differ
```

`play-turn` prints what was bought, each attack with its odds and expected TUV swing (by the AI's own
calculator, before the battles), the moves, and what stands next to an enemy at the end. It never
changes the save it plays from or overwrites another. Without `build=` it plays the current source.
The same save always rolls the same dice, so two builds have the same luck until their battles
differ. The AI itself is not repeatable: one build can buy and move differently each time, so play
each build a few times before crediting a difference to the change.

A script (see Scripted turns) can play the turn instead; Hard Beta plays the phases it leaves out:

```
just dry-run game.tsvg turn.json                 # odds and refused moves, with other dice; writes nothing
just play-turn game.tsvg next.tsvg turn.json     # any FAILED line, also too few units: writes nothing
just force=true play-turn game.tsvg next.tsvg turn.json   # save all the same
```

- In the client: SINGLEPLAYER, Saved Game, pick the file, leave every player on Human, PLAY. The
  AI's powers stay on Human too, or the client plays their turn at once. Save (Ctrl+S) as soon as the
  next turn is the AI's. Who plays whom is kept in the save.
- You pick the casualties of the AI's units when you attack them; Hard Beta picks yours.
- `triplea` must be the client's version or close to it. Keep the saves in a folder both users can
  write, eg: under `/home/dan/work`. Clients from before Dec 27, 2026 (triplea #15496) write saves
  only their owner can read; `chmod g+r` those.

## Hand-made positions

`positions/` holds small situations with a pass or fail each: "Germany can take a nearly empty London
this turn", "keep the garrison home". A game plays one or a few turns, so a run takes minutes and
shows which skill an AI lacks. It doesn't say how strong an AI is; full games do that.

```
just positions                     # Hard Beta on every position, then who met which goal
just ai=Hard kata='sealion-*' positions
just answer=good positions         # play each position's scripted good answer instead (or bad)
just passes                        # the table again: every AI's latest run on each triplea commit
just open-position sealion-hold    # play it yourself in the client, all sides
just ai=Hard watch-position sealion-hold  # watch an AI play all sides
```

A position is a folder with a `kata.yaml` as below and two scripted turns, `good.json` and
`bad.json` (see Scripted turns). It names only what differs from the map's own setup; a territory it
names holds exactly the units listed, so `{}` empties it. `cargo` lists each loaded transport's load,
whose units are also counted in `units`. `clear: true` starts from an empty board instead: a
territory the position doesn't name keeps its owner but no units, so name every capital and factory
the AIs should care about.

`goal` says who must own what when the game stops. `tuv_swing: <n>` in it asks that the game's battles
won the seat at least that many TUV net: what the enemy lost minus what the seat lost, the enemy's
reply included, without factories and AA guns. Use it for a blunder that costs units and not land.
`just positions` prints the mean swing next to the passes, which tells two builds apart sooner than
the passes do. `max_lost: {armour: 1}` caps what the seat may lose of a unit type, for a blunder TUV
can't see: three tanks cost what five infantry do. `place: <territory>` limits both to the battles there,
and `attacked: true` to those the enemy started, for units left where it can kill them.

```yaml
description: Germany can land six units in London next turn. London must be reinforced now
start:
  map: ../../kata/lhtr/lhtr.xml   # positions may share a kata's map
  position:
    round: 1                      # default 1
    player: British               # whose turn starts
    pus: {British: 30}
    territories:
      United Kingdom: {owner: British, units: {British: {infantry: 2, factory: 1}}}
      7 Sea Zone:
        units: {British: {transport: 1, infantry: 2}}
        cargo: {British: [{infantry: 2}]}
seats: [Allies]
reference_ai: Hard                # a scripted enemy needs Hard or Hard Beta
scripts: [{player: Germans, round: 2, file: strike.json}]
goal: {British: [United Kingdom]}
limits: {rounds: 2, stop_after: Germans, min_games: 10, max_games: 10}
```

Before trusting a new position, play both answers: the good one must nearly always pass and the bad
one nearly always fail. If the enemy has to attack for the position to mean anything, script the
attack, or an AI that leaves the place empty passes because nobody came. Take away what else could
decide it: allies' planes and transports that would come to the rescue, or a counterattack that makes
the "right" move a bad one.

### Cut a position out of a game

A blunder seen in a saved game becomes a position with one command. It plays a frozen build (see
`freeze`), and takes a few minutes:

```
just build=<name> cut-position <save> <round> <player> <name> '<goal>'
just build=main cut-position game.tsvg 5 Americans empty-carriers '{place: 51 Sea Zone, attacked: true, max_lost: {carrier: 0}}'
just kata_dir=drafts build=main kata=empty-carriers run   # play the result
```

Name the turn that made the mistake, not the one that paid for it, and a `goal` the saved game missed:
a `place` with `tuv_swing`, `max_lost` or both, and mostly `attacked`. The power whose attack made it miss the goal ends each
play. The recipe

1. exports the turn start and plays the full board 20 times. If the AI meets the goal in more than
   half of them, it stops there and writes nothing;
2. empties the board region by region (connected chunks, two steps deep, everything beyond the place's
   neighbors), then takes the other powers' PUs. It tries all at once, then halves, the farthest
   first, and keeps a cut if the goal is still missed at most 20 points less often. Capitals and
   factories keep their buildings, guns and slow units, so no AI sees a free capital;
3. plays the result 20 more times, takes back the last cuts if it fails that, and plays it 10 times
   with Low Luck, which can change what the AI picks;
4. writes `drafts/<name>/`, with the measured numbers on top of `kata.yaml`.

A draft isn't a position yet: check in `build/cuts/` that the goal is missed for the reason you meant,
write `good.json` and `bad.json`, and move the folder to `positions/`. The export leaves out tech and
bombing damage; the recipe warns when the turn had any.

## Early stop against a stored run

The question a run answers is "which variant moves the numbers most, and soonest", against runs
already on disk; the baseline is not replayed. With `baseline=<run dir>`, a kata stops starting
pairs once, on every seat, its primary metric's mean final gap differs from the baseline's with a
99% CI that excludes 0 (after `min_games`, at least 2, in both runs). The run prints `EARLY` and
the difference. This is the runner's only look at results while it plays; checking after every
pair inflates false stops, hence the 99% level. Measure with the tabulator, not the stop.

## Open a kata in the client

`just open <kata>` launches the TripleA client on the kata's start file. To change a
save-start position, edit it in the client and save over the kata's `.tsvg`.

## Decisive end

A full game ends early, as a win, once one alliance has led at two round ends in a row: more
than 10% more unit value and more income than everyone outside it, all its own capitals held, and
at least one enemy capital held. The round cap still applies. The thresholds are constants in
`runner/Decisive.java`, shared by every kata; a `stop_after` kata never uses the rule. The scorecard
counts a decisive game as a win for the leader; `end` in `games.jsonl` tells them apart.

## Focused runs: one turn, with detail

To study how an AI plays one position (a bug report, a specific turn), drop in a kata
for it and run only that. `limits.stop_after` ends each game when the named *player's* first
turn ends, so `rounds: 1, stop_after: Russians` plays Russia's turn and nothing after it.
A kata with `stop_after` records detail (override with `detail: true|false`):

- `steps.jsonl`: after each non-bid step of the seat's players, every land territory's owner and
  every unit-holding territory's units by type, split into the seat's side (`u`) and the rest
  (`e`). The tabulator tallies it per run: seat-owned % and mean seat units per territory per
  step, keeping the territories where the runs differ or the outcome varies (all of them in
  `scorecard.json`, the top 15 per step in the terminal).
- `logs/<kata>/<seat>/<pair>.log`: the Pro AI's own log for each game (what its log window
  shows; `=== round N <step>` lines mark where each step starts). Grep these for why.

```yaml
description: Russia round 1 on WW2v5 (forum 81063), one turn
start: {map: game.xml}          # copy the map's game XML next to this file
seats: [Allies]
limits: {rounds: 1, stop_after: Russians, min_games: 10, max_games: 10}
```

Games run one at a time in one JVM: a kata of 10 pairs takes minutes, and the default 2g heap
(`-Pheap=`) is plenty.

## Add a metric

Implement `metrics.Metric` (a value summed over a group of players) and add it
to the list in `metrics.Metrics`. The runner computes the gap. A metric that
counts what happens over a game overrides `start` and gets fresh instances per
game; the running totals below share one `GameHistory`.

Current metrics:

- Board: `tuv`, `income` (production), `pus` (on hand), `units`, `vc` (victory cities). `tuv` and
  `units` count every unit, including ones a map's display settings hide, since a headless run has
  no map resources.
- Running totals from the start, by diffing the board at each snapshot: `bought_tuv` (unit value
  put on the map), `lost_tuv` (unit value lost from it, killed or captured), `captures` (land
  territories taken), `recaptured` (captures lost again to the enemy within a round). So `tuv` is
  the start plus `bought_tuv` minus `lost_tuv`, and the `lost_tuv` gap is the trade balance. A unit
  bought and lost between two snapshots shows in neither.
- Next-turn threats, from Pro AI's enemy reach model (strongest single enemy player per territory,
  "likely wins" at its strength estimate of 60, 50 being even); lower is better: `exposure_air` and
  `exposure_land` (enemy attack power with a likely win in reach), `capitals_threatened` (own
  capitals a likely win can take), `transports_exposed` (transports in attackable sea zones with no
  own warship), `navy_exposed` (warship TUV in sea zones where the enemy likely wins).
- Threat projection, from the same reach model; lower is better: `defense_short_land`, the PUs of
  defenders a side lacks on land against the strongest attack on each territory, each capped at what
  losing it costs, and `land_threatened`, for each own territory the firepower that can hit it
  (expected hits a round) times its production. Read them only next to `tuv` and `income`: whoever
  holds more land also has more to defend, so alone they say almost nothing.

## Raw data (schema 1)

The runner never analyses; the tabulator reads only these files.

- `run.json`: `schema`, `ai`, `build` (frozen build name, or null), `git_sha`, `git_describe`, `git_dirty` (the triplea
  commit under test), `benchmark_sha`, `benchmark_dirty` (this repo, which holds the kata), `workers`,
  `minutes` (the deadline, 0 for none), `thorough`, `answer` (the scripted answer played, or null), `baseline` (or null), `java`, `cpus`, `started_at`, `ended_at`, and `kata`: each descriptor as resolved.
- `games.jsonl`, one per game: `kata`, `seat`, `pair`, `game` (id), `ai`, `reference_ai`, `seed` (null for
  now), `status` (`ok`, `timeout`, `crash`), `winner` (alliances joined by
  `+`, or null), `winners` (players), `rounds`, `capped`, `stopped` (ended by `stop_after`),
  `end` (`won`, `decisive`, `stop`, `cap`, `timeout`; null on a crash), `error`, `wall_seconds`,
  `cpu_seconds`, `goal_met` (null without a goal), `tuv_swing` (the enemy's `lost_tuv` minus the seat's, over
  `battles`), for a human start `human_missing` (what the map lacked), and with scripts
  `script_log`. `battles` lists every battle, read from the save's history: `round`, `place`, `water`,
  `attacker`, `seat_attacks`, and for the `seat` and the `enemy` what they lost (`lost_tuv`, `lost`) and
  how the `power` that lost the most stood: its TUV before the battle (`power_tuv`) and at the start
  (`power_start_tuv`), whether it had had a turn (`power_moved`), and the round its capital falls, from
  this one on (`capital_falls`, or null). Bombing raids are left out.
- `steps.jsonl` (detail kata only), one per recorded step: `kata`, `seat`, `pair`, `game`,
  `round`, `player`, `step`, and `territories`: `{<name>: {o: owner, s: owner is in the seat, u:
  {<unit type>: n} seat's units, e: {<unit type>: n} everyone else's}}`.
- `snapshots.jsonl`, one per player-turn end plus one with `last: true` for
  the final state: `kata`, `seat`, `pair`, `game`, `round`, `player`
  (whose turn ended; null on the last record), `turn_index`, `last`, and
  `metrics`: `{<id>: {seat, enemy, gap}}`.

Runs recorded before Dec 27, 2026 lack `battles`; `just battles <run>` adds them to a finished run
that still has its `saves/`. The baselines stored before then have none, so they can't be scored on
lopsided battles.

The run folder also has `saves/`: every finished game (about 160 KB each), to open in the client
and step through its history.

## Keeping results

`just keep <run> <name>` copies a clean run, minus `logs/`, `saves/` and `steps.jsonl`, to
`results/baselines/<name>/`; commit those and pass one as `baseline=`. `results/experiments/` is
ignored scratch space. Without `steps.jsonl`, a comparison with a stored baseline has no territory
tallies; the run's own scorecard does. Push a baseline only when its `git_sha` is on a triplea remote.

`results/baselines/hard-16` is the standard baseline: Hard 16 against itself on every kata. `just
run` compares each new run with it, and `just standings` every stored run played against Hard 16.

`just db` loads the stored runs and the ones in `build/` into `build/benchmarks.db`, rebuilt each
time. Tables: `runs` (`stored` 1 for the ones in `results/`), `games` (`score` 1, ½ or 0; `save`),
`rounds`, one row per game, round and metric with `seat_value`, `enemy_value` and `gap` at the
round's end, rounds counted from the kata's first, and `battles`, with the seat's `net` TUV loss,
`lopsided` and `forced` (see the scorecard). For example, each run's mean gaps at round 3, and its
lopsided losses by land and sea, attacking and attacked:

```
just db "select ai, git_sha, kata, seat, metric, count(*) n, avg(gap) from rounds join runs
  using (run) where round = 3 and metric in ('tuv', 'income') group by run, kata, seat, metric"
just db "select run, water, seat_attacks, forced, count(*) battles, sum(net) tuv from battles
  where lopsided group by 1, 2, 3, 4"
```

## Scorecard

The tabulator is its own module, `analysis/` (`:analysis`). It reads only the raw
data files above and has no engine dependency, so any run folder, old or copied from another
machine, can be re-tabulated after the analysis changes.

It writes `scorecard.json`, `scorecard.html` (self-contained) and `scorecard.txt`. One run is written
into its own folder, several into a new `build/compare-<timestamp>`.

With several runs, the terminal and the top of each file show every later run against run 1:

- Per kata seat, the difference in the mean `tuv` and `income` gap at the end of each round, with a
  95% Welch CI. A game decided earlier counts with its final gap. Only rounds both runs reached are
  compared.
- The trend: each game's least-squares change in gap per round, differenced the same way. It needs 3
  rounds.
- The mean over all kata seats, each weighing the same, in percent of the board (both sides' TUV or
  production in run 1 at that round), so a big map doesn't drown a small one.
- `score`: win 1, loss 0, anything else ½, on the seats where any game was decided.
- `lopsided`: the battles a game the seat lost by 15 TUV or more, net of what it killed, whoever
  attacked, and their TUV; lower is better. `unforced` leaves out those the power that lost the most
  had no way out of: its capital falls that round or the next, it had less than a quarter of its
  starting TUV left, or it hadn't had a turn yet, so the start position decided it. In a game's last
  round nothing says whether a capital falls in the next. `just worst <run>` lists a run's biggest
  unforced ones, with the saves.

Each line of the mean says how many kata seats it covers: a kata only counts in the rounds it plays,
and a seat whose games don't vary at all in either run but differ is left out, since nothing says how
sure that difference is.

Below that are the box scores, one per kata seat with every metric. Cells are the mean gap at each
game's final snapshot with a 95% Student-t CI; each run after the first gets a diff row, that run
minus the first, with a Welch CI.
Only `ok` games count; crashes and timeouts show in the record column.
A `WARNING` line (and an HTML note) appears when runs played a kata to different round caps (eg
`thorough=true` against not), or against a reference AI that isn't the same code in both: another
AI, or `Hard` built from another commit.
A diff cell's `@tN` is the first turn index where that metric's mean gap already differs from run
1's with a CI excluding 0: how soon a change shows, where the diff itself shows how much.
Trajectory charts plot the mean gap per turn index with n per point, since
games that end early drop out of later turns.

Runs written when the runner still played a control AI also hold `arm`
(`control` or `experimental`) on each record; the tabulator uses only the
`experimental` games, so those folders still compare.

## Develop

`./gradlew -Ptriplea=../triplea check` runs the tests and PMD (using triplea's `.build/pmd.xml`).
The configuration cache stays off: with it on, every build in this composite ends failing on
triplea's `failedTestsService`.
