# ai-benchmark

How to judge and benchmark an AI. `README.md` is the full reference; open it only for what this
doesn't cover.

## How we judge an AI

The question is never "did it win", since maps aren't balanced. It is: **in the same seat, against
the same opponent, does it do better than another AI did?**

1. **Same opponent.** Everything plays against `Hard 16`, the Hard AI of the first version 16
   release, kept as is in `hard16/`. It still runs on the engine under test, so a change to the
   battle calculator reaches both sides and shows less than it does. Never use `Hard` or `Hard Beta` as the reference to compare two
   triplea commits: both sides would get the change, and it cancels out.
2. **Same seat.** Axis is compared with Axis and Allies with Allies, map by map.
   `results/baselines/hard-16` (Hard 16 against itself) says how each seat goes when both sides are
   equal. `just run` compares with it by itself.
3. **Every round, TUV and production.** Read the difference in the TUV and production gaps at the
   end of round 3 first, then the other rounds, then the trend: how much more it gains per round
   than the baseline did. Round 3 already says a lot about who will win: over 130 LHTR and WW2v3
   1941 games of up to 20 rounds, its correlation with the result within a map and seat was 0.57 for
   TUV and 0.49 for production (at round 1, 0.33 and 0.18).
4. **Lopsided battles.** One lost by 15 TUV or more, net, is probably a blunder unless it was forced
   (Dan, Dec 27). `unforced` says how much a game loses that way; `just worst <run>` lists the biggest,
   to find out which step walked in. It explains a TUV gap and doesn't add to it: over 650 games what was
   lost by round 3 says nothing about round 8 that the gap at round 3 doesn't.
5. **Win rate last.** Few games are decided within 8 rounds, so it needs far more games. To confirm
   a result by wins, play both the AI and `Hard 16` with `thorough=true` and tabulate those two; the
   stored baseline stops at 8 rounds.

**Never judge two versions by playing them against each other, not even with sides swapped** (Dan,
Dec 27). Map balance is often far bigger than what one behavior change is worth, so that mostly measures
the map. To compare A with B, each plays the same seat of the same map against the same reference, and
A's result is held against B's:

```
right:  A (Axis) v Hard 16   against   B (Axis) v Hard 16       and the same for Allies
wrong:  A (Axis) v B (Allies), then B (Axis) v A (Allies)
```

This also holds for two variants behind a flag, and for adding up an AI's Axis and Allies margins into
one number: report the change per seat. One reference can hide a weakness it shares or never
punishes, so confirm an important result against a second reference (none is stored yet, see
`ideas.md`).

Before believing a difference:

- Decide what you expect to move before the run, and look at that row. In a column of
  20 kata seats, about one shows a `*` by luck. The mean over the seats is the verdict; a single
  seat is a lead to replay with more games. Only kata that play 3 rounds or more count in the round
  3 mean and the trend, so check the `seats` column.
- No `*` means "not shown", not "no effect". Say how wide the ± is: that is the smallest effect
  the run could have seen. A single full-game seat with 20 games against 10 has about ±50 TUV at
  round 3, with 3 or 4 games ±100. Four seats of 20 against 10 together have ±2% of the board.
- A `WARNING` about the reference AI means the runs can't be compared at all; about the round cap,
  that only the rounds both played can.

## Scenarios first, full games to validate

Dan, Dec 28: small scenarios made from real blunders are the main loop. Full games are for validation
and overnight: a run takes half an hour and can't see less than about 3%. An AI that fails a small
tactical scenario won't win on a whole map either.

1. A blunder found in a game becomes a scenario (`positions/`, see "Hand-made positions" in
   `README.md`), and a new rule has to pass the ones it is about before it plays full games. `just
   cut-position` cuts one out of a save.
2. Every scenario gets a twin where the opposite move is right, so that no rule passes by always doing
   the same thing.
3. About a third is held back: report them, never tune on them. October's rules worked on the games
   they were tuned on and failed on others.
4. Passing is needed, not enough. The cheaper trades of Dec 28 saved two tanks a game for Germany and
   still lost, because its big attacks got weaker. So full games judge several rules together.

## When to keep a change

**No worse is the bar** (Dan, Dec 27). Small gains add up, and a run of 120 games can't show them: its
±3% of TUV at round 8 is wider than most single rules are worth.

- **Keep** a change that does what it is for (a position, or a count over saved games) and isn't
  clearly worse in full games. Don't drop it, or hold it back, for lacking a clear gain. Say "no
  worse", never "better", until a run shows it.
- **Clearly better:** find out why, and push further that way.
- **Clearly worse** (the interval excludes 0): find out why before giving up the idea. Often the rule
  is right and its trigger is wrong.
- **Check the pile, not only the pieces.** Small losses hide as well as small gains do. After every few
  kept changes, play all of them together against the version before the first, with at least twice
  the games. In October seven sensible rules, several of them neutral alone, went 7-23 together as the
  Allies.

Measure every change before keeping it, and store what you measured (`just keep`), so the next session
doesn't have to replay it.

To check one skill (does it defend a capital, does it use its transports), use the hand-made
positions: `just positions`, see "Hand-made positions" in `README.md`. They show what an AI can't do,
not how strong it is.

## Ideas

`ideas.md` lists every idea for a stronger AI, with its status and result. Read it before starting AI
work. Add each new idea the moment it comes up, and update its row when it is built, measured or
dropped.

## Where we stand

```
just standings          # every stored AI against Hard 16, one block each
just db "<sql>"         # any question across all runs, stored and local (tables runs, games, rounds)
```

After a merge that changes the Pro AI, store a new run of `Hard` and `Hard Beta` from triplea's
`main`. Replay `hard-16` too when the engine's rules or the kata changed.

## Compare triplea revs

```
just compare <base rev> <candidate rev>     # eg: just compare origin/main pr/15228
```

Revs resolve in `../triplea`; `pr/<n>` (a PR's head) and `origin/<branch>` are fetched first. Use
`origin/main`, not `main`, which may be stale there. Each rev is cloned and frozen under `build/`
(reused next time, unless the runner changed) and played for `minutes` (default 20), one rev after
another, then tabulated against the first. Overrides go before the recipe: `just kata='bw42v3-*'
minutes=60 compare origin/main pr/15228`.

The terminal shows each later run against run 1: the mean over all kata seats per round, the trend
and the win rate, then one row per kata seat at round 3, `*` where the 95% CI excludes 0. Every
round of every seat and the other metrics are in `scorecard.txt`, the charts in `scorecard.html`,
both in the folder it prints.

`just tabulate results/baselines/<name> <run dir>` compares a run with a stored baseline instead
of replaying the base. `just keep <run dir> <name>` stores one; commit it, and push it only when
its `git_sha` is on a triplea remote.

A triplea rev before #15230 (dd8130fef9) won't freeze with this runner; see `compare` in `README.md`.

## Running one

- One benchmark at a time. `run` and `compare` take `build/.run.lock` (a second prints `WAITING`),
  and the pool holds new games back while the box is short of memory or CPU (`HOLD`). Never start
  benchmark JVMs by hand or several at once: three at once got OOM-killed.
- Start it with `run_in_background` and wait for the completion notice. Don't poll, sleep, or tail
  the log meanwhile; read the summary once at the end.
- Each rev takes about `minutes` plus its slowest started game: 20 min at the default, measured.
