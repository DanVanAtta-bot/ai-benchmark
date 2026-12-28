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
- **Going from capital to capital is a good path only if it can be paid for.** A landing across the sea
  costs the attacker several times what the defender spends to stop it, unless the defender is busy
  on another front.
- **The UK harasses.** Its worst outcome is Germany ignoring it to go after Russia. It should draw
  about 30 PUs a turn from Germany, and trading a transport and two infantry for a German fighter is
  a great trade: UK PUs for German PUs helps Russia.
- **The Allies need 4 to 5 rounds to get going.** Russia turtling in round 4 loses the game; in
  round 7 the others are strong enough.
- **Turtle late, and then completely.** All infantry is right only with plenty of air support or when
  turtling. For Russia round 7 is a reasonable time, round 3 or 4 means the Axis is far ahead. Once
  Moscow is about to fall, take no territory: Germany gets that income anyway, and the units are
  missing from the defense.
- **Extra units in a won battle are wasted.** One more unit costs the attacker almost nothing to kill,
  so send no more than the capture needs. Attack power 6 is close to one sure hit; beyond that the
  bomber should bomb or fight elsewhere. Whatever ends its turn next to the enemy will be traded for
  the enemy's cheapest units.
- **Bring something cheap to lose.** Infantry on land, destroyers and submarines at sea take the hits,
  so planes, tanks and big ships survive. The usual attack on one ship is a destroyer with a bomber
  or two fighters.
- **Air is leverage.** It adds firepower to a trade at almost no cost. A power wants one plane per
  territory it trades each turn (often 4); the side without planes sends 3 land units where the other
  sends 1. Keep armies out of reach of enemy air, or make them small.
- **Never give away a fighter on defense.** It belongs in a front territory only if that will hold.
- **Ships stay together.** A lone ship or a spare transport within reach of a bomber is a blunder. A
  carrier always has fighters on it; without them two destroyers are the better buy.
- **Travel time is a cost.** A unit is worth its price plus the turns it needed to get there. A factory
  in captured France cuts the way from the US to Germany from 3 turns to 1, which often decides the
  game; making the enemy travel far is a gain too.
- **A new factory is for when the forward ones are full**, and never behind them: units from Eastern
  Canada still need a transport or a turn of flying.

## Attacks

| Idea | From | Status |
|---|---|---|
| Add the threat an attack removes to its score | Dan, Dec 27 | **built**, branch `proto/threat` 66e1b08705. Russia R1, 20 games: alone it changes little, still never both Ukraine and Baltic |
| Let border guards attack when an idle unit next door can replace them. Beta holds back one unit per border territory before it attacks; on Russia R1 it picked both Ukraine and Baltic in 40 of 40 games and always dropped one for lack of that infantry | Dan's review of game 1 and its logs, Dec 27 | **built** on the threat score, branch `proto/guards` e53d36ec2e. Russia R1, 20 games: both attacks in 20 (main 0), and TUV +3.7% ±3.4 at round 3, +3.9% ±3.5 at round 4 against main. Full games, 120: against main no loss and no clear gain (TUV +0.7% ±1.3 at round 3, +1.8% ±3.2 at round 8; production +2.7% ±4.2); without that score the second attack is worth about zero and was saved in 4 of 12 tries. Also in `proto/combo2` b8e3849f50 |
| Give up a cheap attack when a more valuable one is dropped for lack of units. Without the 65% capture rule, Beta added Norway and then dropped an almost empty Berlin in 7 of 20 games | positions runs, Dec 27; Dan's "three attacks spread too thin" | **built** on everything above, branch `proto/combo3` 2cec1ab104. Russia R1, 20 games: both attacks in 20, TUV +3.6% ±3.0 at round 3, +4.6% ±3.6 at round 4 against main. Takes both the nearly empty London and Berlin in 9 of 10 games each (main 2 and 9) |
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
| Land one infantry, not a tank and an infantry, on a territory that is empty and can't be held | Dan's review of game 4, Dec 27 | **built**, branch `proto/no-waste` 021c8d1fc0, not measured yet. Cause: a transport always loads its strongest cargo (`ProTransportUtils.getUnitsToTransportFromTerritories`). UK round 1 did it in France in 40 of 40 games |
| Send each plane where it adds the most, not where the win chance is lowest | Dan's review of game 4, Dec 27 | **built**, branch `proto/no-waste` b5ab1436aa, not measured yet: a plane its attack wins without goes where it gains at least 1 TUV, or stays out. UK round 1 sends bomber and fighter against one fighter in Morocco in 40 of 40 games. By simulation the bomber adds 0.8 TUV there and 3.3 against the fleet in sea zone 5, where a fighter was lost in 10 of 40 |
| Add a destroyer to air attacks on ships, to take the hit | Dan's review of game 4, Dec 27 | **idea**. US round 1, sea zone 53: +1.5 TUV by simulation with the destroyer from sea zone 44 |
| Bomb with a bomber that has no better attack, also past an AA gun | Dan's review of game 4, Dec 27 | **idea**; today a bomber is only moved from a won attack to a raid on a factory without AA |

## Purchases

| Idea | From | Status |
|---|---|---|
| At least one artillery in an infantry stack; eg 3 infantry become 1 artillery and 1 tank | Dan, Dec 27 | **built**, branch `proto/arty` 462e439d51: one swap a turn, only when nothing bought supports the stack and it still holds |
| A support fighter for powers with a land front, to make trades cheaper | Dan, Dec 27 | **built**, branch `proto/fighter` 6aca45d6c2: buys one when it owns none, the capital holds and enemy land units are within 3 territories |
| Count the attack bonus artillery gives when upgrading infantry with spare PUs | code reading, Dec 27 | **idea**, partly covered by the artillery branch |
| Place the artillery where it can join next turn's attack, the tank further back | Dan, Dec 27 | **idea** |
| Don't buy a factory because PUs outrun the slots when ships or planes could use them | Dan's review of game 4, Dec 27 | **building**, first a build without the rule. The rule (#15226, Nov 8) compares PUs with slots times the average land unit cost, so it ignores ships: the UK bought a factory in round 1 in 60 of 60 games of the Russia R1 position and nearly always another in round 2, at 15 PUs each, in India, South Africa, Eastern Canada or Borneo. It came in between Nov 3 and Nov 8, when part of October's gain was lost |
| Buy a carrier only with fighters to put on it, and place it with the rest of the fleet | Dan's review of game 4, Dec 27 | **idea**; mostly right already, sea zone 7 in 39 of 41 purchases |
| A US factory in France once it can be held | Dan's review of game 4, Dec 27 | **idea** |
| Buy planes to match the number of territories traded each turn | Dan's review of game 4, Dec 27 | **idea**, extends the support fighter |

## Sea and transports

Built on local branches, Hard Beta only. Their results are against Hard, not Hard 16, on LHTR and
WW2v3 1941 and 1942, where main scored -61 ±36 TUV.

| Idea | From | Status |
|---|---|---|
| Multi-turn transport trips | Dan, Dec 26 | **measured**: -54 ±39, no measurable difference; https://github.com/triplea-game/triplea/pull/15651 |
| Sea powers buy the fleet before land units until it is dominant enough | Dan, Dec 26 | **built**, part of https://github.com/triplea-game/triplea/pull/15654; not measured alone |
| The same, ahead of garrisons, then transports for stranded troops | Dan, Dec 26 | **built**, https://github.com/triplea-game/triplea/pull/15654; a capital that the next landing would take is defended first, which holds London in `sealion-hold` 10 of 10 (0 without it); not measured alone |
| One plane a turn against landings, once the land attack is winning | Dan, Dec 26 | **built**, `triplea-ai-coast-planes` 1376707c8a; on hold behind the support fighter |
| An outmatched navy runs to the strongest friendly one, or makes a last stand | Dan, Dec 26 | **built**, https://github.com/triplea-game/triplea/pull/15652; not measured alone. |
| All five together | Dan, Dec 26 | **measured**: -79 ±37, no better than main; `triplea-ai-combo` dff5b025a1 |
| Pick landings by the front expected on arrival | AI session, Dec 26 | **idea** |
| An infantry stack in the UK counts as a threat once transports can follow a dominant navy | Dan, Dec 26 | **idea** |
| The US picks Germany first or Japan first and sends everything there: Germany if it got hurt in the Pacific and Japan has not invested in Asia, Japan if Japan bought factories and left a strong US fleet | Dan, Dec 27 | **idea** |
| Japan reacts to the US plan: grow fast in Asia and take India when the US goes to Europe, stay ahead at sea when it does not | Dan, Dec 27 | **idea** |
| Japan's round 1 factories are a bet on the US going to Europe; 30 PUs is almost a carrier with two fighters | Dan, Dec 27 | **idea** |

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
| Japan should not invade North America | Dan, forum topic 4509 | **idea**, counted Dec 27 in 120 games of 8 rounds: Hard Beta's Japan lands in 52 of 60, mostly Alaska from round 3 to 5, brings about 44 TUV, loses about 18 on land for 9 killed and seldom still holds more than one territory; it took Western United States once. Hard Beta as the US lost it in 0 of 60 |
| Count what an overseas invasion costs before going for a capital. To invade the US a power needs about 4 times its income: a navy with carriers and fighters off the coast, a chain of transports, then the troops, while the US only matches planes 3:4 and infantry 1:1. That makes UK production in India and Australia, and Russia by Siberia or China, the better targets | Dan, Dec 27 | **building**, branch `proto/overseas`. Cause: `ProTerritoryValueUtils.findEnemyCapitalsAndFactoriesValue` pulls troops and transports harder the richer the enemy is and never counts the cost. First version: scale the pull by my income over 4 times the owner's, unless my side has a factory on that land mass, so landings in Europe keep their value |
| UK reinforces Karelia by transport when a few units tip the defense | Dan, Dec 27 | **idea** |
| Keep lone ships with the fleet: the UK destroyer of sea zone 9 joins it in 29 of 40 games and wanders off alone in the others | Dan's review of game 4, Dec 27 | **idea** |
| Give up a front territory that falls anyway: leave an AA gun against blitzing, and no allied fighter | Dan's review of game 4, Dec 27 | **idea** |
| Leave something near France to retake it. Partly an artifact: Germany had no PUs in game 4 | Dan's review of game 4, Dec 27 | **idea**, look again in a corrected game |
| UK measured by the PUs it draws from Germany each turn (target about 30) | Dan, Dec 27 | **idea**, needs a metric |
| Japan's opening: Hard spends round 1 on a factory in 19 of 20 games, Beta in 14 | Dan and game review, Dec 27 | **idea**, cause not studied |

## Measuring

| Idea | From | Status |
|---|---|---|
| Rounds Russia holds Karelia and Caucasus, and German tanks in reach of its factories, as a score | Dan, Dec 27 | **idea**; counted by hand on 40 games: Beta's Russia held Caucasus at round 5 in 9 of 20, Hard's in 16 |
| Save every benchmark game, so a person can open and review it | Dan, Dec 27 | **built**, `saves/` in each run folder (8142f90) |
