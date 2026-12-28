# Ideas for a stronger Pro AI

Every idea for how Hard Beta could play better, so none is lost between sessions. Add an idea the
moment it comes up, with who suggested it. Change its status when it is built, measured or dropped,
with the numbers; never delete a row, since a rejected idea with its reason is worth keeping.

`ideas-october.md` lists the 115 ideas of October 2026, with what each scored and whether it shipped.
Check it before building something: it may have been tried.

Status: **idea** (not built), **building**, **built** (where), **measured** (result against Hard 16,
judged as in `CLAUDE.md`), **shipped** (PR), **dropped** (why).

## Principles (Dan's reviews of AI games)

- **Threat projection decides what to attack.** The worth of killing a unit is how many defenders we
  no longer need next turn, over all the places it could hit. Places we can readily counterattack
  need fewer. On WW2v3 1941 a German tank in East Poland reaches six Russian territories, an
  infantry two.
- **Kill the fast units first.** Without tanks and fighters, Germany's infantry rebuilds too slowly
  to threaten anything, and it is contained.
- **Units far from home are worth more dead**, since replacements take turns to arrive.
- **The best defense is sometimes a strong offense.** Trading infantry one for one to take a forward
  territory is good for the side that can retake it.
- **Light or heavy, not in between.** Either take a territory with as few cheap units as possible,
  because they will be wiped out, or go heavy enough to hold it.
- **Don't strand tanks.** A won battle that leaves lone tanks in front is a good trade for the enemy.
- **Three attacks spread too thin lose all three.** Pick the ones that make our factories safe, so
  they can build units for the counterattack.
- **Infantry first, but not only infantry.** A stack needs about one artillery, or a support fighter,
  to have any combat power. Hard goes too far the other way: it buys artillery to defend with.
- **The UK harasses.** Its worst outcome is Germany ignoring it to go after Russia. It should draw
  about 30 PUs a turn from Germany, and trading a transport and two infantry for a German fighter is
  a great trade: UK PUs for German PUs helps Russia.
- **The Allies need 4 to 5 rounds to get going.** Russia turtling in round 4 loses the game; in
  round 7 the others are strong enough.

## Attacks

| Idea | From | Status |
|---|---|---|
| Add the threat an attack removes to its score | Dan, Dec 27 | **built**, branch `proto/threat` 66e1b08705. Russia R1, 20 games: alone it changes little, still never both Ukraine and Baltic |
| Let border guards attack when an idle unit next door can replace them. Beta holds back one unit per border territory before it attacks; on Russia R1 it picked both Ukraine and Baltic in 40 of 40 games and always dropped one for lack of that infantry | Dan's review of game 1 and its logs, Dec 27 | **built** on the threat score, branch `proto/guards` e53d36ec2e. Russia R1, 20 games: both attacks in 20 (main 0). That position wrongly gave Germany 0 PUs, so its later numbers are being replayed; without that score the second attack is worth about zero and was saved in 4 of 12 tries. Also in `proto/combo2` b8e3849f50 |
| Give up a cheap attack when a more valuable one is dropped for lack of units. Without the 65% capture rule, Beta added Norway and then dropped an almost empty Berlin in 7 of 20 games | positions runs, Dec 27; Dan's "three attacks spread too thin" | **built** on everything above, branch `proto/combo3` 2cec1ab104; not measured yet |
| Count relief for an ally, so the UK values killing a fighter that threatens Russia | Dan, Dec 27 | **built**, part of the same branch |
| Price the threat by a real defense estimate per territory, less where a counterattack is cheap, instead of fixed weights (factory 1, other land 0.25) | Dan, Dec 27 | **idea**, next step if the first version helps |
| Threat score, cheap trades, support fighter and artillery together | Dec 27 | **built**, branch `proto/combo` 5f64f8ec43 |
| Don't drop low-value attacks near the capital in defensive stance; that is when killing tanks matters most | code reading, Dec 27 | **idea**; the threat score lifts some of them above the cutoff |
| Predict which enemy fleets an ally will sink, and plan as if they were gone (Russia R1: the UK sinks the Baltic fleet in 19 of 20 games) | Dan, Dec 27 | **idea** |
| Choose light or heavy when capturing, by whether the territory can be held | Dan, Dec 27 | **idea** |
| Prefer attack sets that leave our factories out of reach next turn | Dan, Dec 27 | **idea** |
| Don't leave lone tanks in front after a win | Dan, Dec 27 | **idea** |
| Allow cheap trades again: Beta refuses an attack that captures under 65% of the time, even at 90% to win (1 infantry and a fighter against 1 infantry) | October's list and code reading, Dec 27 | **built**, branch `proto/trade`; a suspect for the gain lost between Oct 31 and Nov 8 (#15159), but Nov 3 has it and is only slightly below Oct 31. Russia R1, 20 games: no change in the attacks. Position sealion-take: London taken in 8 of 10, against 2 of 10 with the rule |
| Look again at calling off an attack after one bad round (Russia R1, Baltic) | game review, Dec 27 | **idea**; retreats in round 1 were 2 of 20 games for Beta, 5 of 20 for Hard |

## Purchases

| Idea | From | Status |
|---|---|---|
| At least one artillery in an infantry stack; eg 3 infantry become 1 artillery and 1 tank | Dan, Dec 27 | **built**, branch `proto/arty` 462e439d51: one swap a turn, only when nothing bought supports the stack and it still holds |
| A support fighter for powers with a land front, to make trades cheaper | Dan, Dec 27 | **built**, branch `proto/fighter` 6aca45d6c2: buys one when it owns none, the capital holds and enemy land units are within 3 territories |
| Count the attack bonus artillery gives when upgrading infantry with spare PUs | code reading, Dec 27 | **idea**, partly covered by the artillery branch |
| Place the artillery where it can join next turn's attack, the tank further back | Dan, Dec 27 | **idea** |

## Sea and transports

Built on local branches, Hard Beta only. Their results are against Hard, not Hard 16, on LHTR and
WW2v3 1941 and 1942, where main scored -61 ±36 TUV.

| Idea | From | Status |
|---|---|---|
| Multi-turn transport trips | Dan, Dec 26 | **measured**: -54 ±39, no measurable difference; `triplea-ai-transport-plan` 8d7ff09e84 |
| Sea powers buy the fleet before land units until it is dominant enough | Dan, Dec 26 | **built**, `triplea-ai-fleet-first` 5cc0c41df7; not measured alone |
| The same, ahead of garrisons, then transports for stranded troops | Dan, Dec 26 | **built**, `triplea-ai-lift-first` 9a83ff1f66; not measured alone |
| One plane a turn against landings, once the land attack is winning | Dan, Dec 26 | **built**, `triplea-ai-coast-planes` 1376707c8a; on hold behind the support fighter |
| An outmatched navy runs to the strongest friendly one, or makes a last stand | Dan, Dec 26 | **built**, `triplea-ai-navy-run` 67b4d1ae16; not measured alone |
| All five together | Dan, Dec 26 | **measured**: -79 ±37, no better than main; `triplea-ai-combo` dff5b025a1 |
| Pick landings by the front expected on arrival | AI session, Dec 26 | **idea** |
| An infantry stack in the UK counts as a threat once transports can follow a dominant navy | Dan, Dec 26 | **idea** |

## Seeing attacks coming

| Idea | From | Status |
|---|---|---|
| Leave no factory too weak at the end of our own turn | Dan, Dec 27 | **measured** (1) |
| Count enemy arrivals per turn, fast and slow | Dan, Dec 27 | **idea** (2) |
| Read what enemy factories build | Dan, Dec 27 | **measured** (3) |
| Assume the enemy sends everything one way | Dan, Dec 26 | **dropped** (4) |
| Buy only what arrives before the target falls | Dan, Dec 27 | **idea**, position ready (5) |
| Count troops already aboard enemy transports | hand-made position, Dec 27 | **measured**: fixed by triplea PR 15634 (6) |
| Beta drops London for a Moscow attack it then drops too | hand-made position, Dec 27 | **idea** (7) |

These were scored on 565 recorded games, as warnings only; no AI plays with them yet.

1. At 10% false alarms, checking at the end of the turn warns of 83% of the factories people lost to
   landings, against 29% at its start. As a fixed rule it still gives 5 false alarms per loss (16 in
   AI games). Hard doesn't check factories when it picks its attacks.
2. Warned of 73% of sea captures three turns ahead in human games, against 60% for today's checks.
   Added after the first results, so it needs a test of its own.
3. A switch to fast units is a real sign in human games: a big attack follows within three turns 21%
   of the time, against 15%. It adds little to what the board already shows.
4. Warned of sea captures worse than today's one-turn check.
5. With Moscow two turns from falling, Germany stops buying anything slower for that front; slow
   units go another way. In `moscow-in-two-turns` ten tanks take Moscow in 9 of 10 games and ten
   infantry in none; with its own purchase Hard takes it in 2 and Hard Beta in 1.
6. A bug: `ProTerritoryManager` deletes a transport's landing options when it has nothing to load,
   which is also true of a full one. In `tokyo-loaded-fleet` Hard sees only the five planes, buys
   nothing for Tokyo and loses it in 10 of 10 games; Hard Beta in 9. With PR 15634
   both hold it in 10 of 10.
7. In `sealion-take` Hard Beta drops London at a 97% win chance while it plans to attack Moscow, and
   ends the turn with neither in 9 of 10 games. Hard takes London in 9. Cause not studied.

## Powers and cooperation

| Idea | From | Status |
|---|---|---|
| UK reinforces Karelia by transport when a few units tip the defense | Dan, Dec 27 | **idea** |
| UK measured by the PUs it draws from Germany each turn (target about 30) | Dan, Dec 27 | **idea**, needs a metric |
| Japan's opening: Hard spends round 1 on a factory in 19 of 20 games, Beta in 14 | Dan and game review, Dec 27 | **idea**, cause not studied |

## Measuring

| Idea | From | Status |
|---|---|---|
| Rounds Russia holds Karelia and Caucasus, and German tanks in reach of its factories, as a score | Dan, Dec 27 | **idea**; counted by hand on 40 games: Beta's Russia held Caucasus at round 5 in 9 of 20, Hard's in 16 |
| Save every benchmark game, so a person can open and review it | Dan, Dec 27 | **built**, `saves/` in each run folder (8142f90) |
