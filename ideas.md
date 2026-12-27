# Ideas for a stronger Pro AI

Every idea for how Hard Beta could play better, so none is lost between sessions. Add an idea the
moment it comes up, with who suggested it. Change its status when it is built, measured or dropped,
with the numbers; never delete a row, since a rejected idea with its reason is worth keeping.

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
| Add the threat an attack removes to its score | Dan, Dec 27 | **built**, branch `proto/threat` 66e1b08705 |
| Count relief for an ally, so the UK values killing a fighter that threatens Russia | Dan, Dec 27 | **built**, part of the same branch |
| Price the threat by a real defense estimate per territory, less where a counterattack is cheap, instead of fixed weights (factory 1, other land 0.25) | Dan, Dec 27 | **idea**, next step if the first version helps |
| Don't drop low-value attacks near the capital in defensive stance; that is when killing tanks matters most | code reading, Dec 27 | **idea**; the threat score lifts some of them above the cutoff |
| Predict which enemy fleets an ally will sink, and plan as if they were gone (Russia R1: the UK sinks the Baltic fleet in 19 of 20 games) | Dan, Dec 27 | **idea** |
| Choose light or heavy when capturing, by whether the territory can be held | Dan, Dec 27 | **idea** |
| Prefer attack sets that leave our factories out of reach next turn | Dan, Dec 27 | **idea** |
| Don't leave lone tanks in front after a win | Dan, Dec 27 | **idea** |
| Look again at calling off an attack after one bad round (Russia R1, Baltic) | game review, Dec 27 | **idea**; retreats in round 1 were 2 of 20 games for Beta, 5 of 20 for Hard |

## Purchases

| Idea | From | Status |
|---|---|---|
| At least one artillery in an infantry stack; eg 3 infantry become 1 artillery and 1 tank | Dan, Dec 27 | **building**, branch `proto/arty` |
| A support fighter for powers with a land front, to make trades cheaper | Dan, Dec 27 | **building**, branch `proto/fighter` |
| Count the attack bonus artillery gives when upgrading infantry with spare PUs | code reading, Dec 27 | **idea**, partly covered by the artillery branch |
| Place the artillery where it can join next turn's attack, the tank further back | Dan, Dec 27 | **idea** |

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
| Save every benchmark game, so a person can open and review it | Dan, Dec 27 | **idea**; a scratch runner already does it |
