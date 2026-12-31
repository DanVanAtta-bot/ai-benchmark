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
- **Threat projection is probably the best sign of how well a country does.** Simulate the next turns,
  raise ours and lower theirs.
- **Several measures side by side until we know which matter:** territories threatened, times the
  firepower that reaches them, times their value (production plus the TUV standing there); and, for
  every place we leave standing, the TUV the enemy's best attack on it is expected to win. A measure
  that works drops when we get punished for a blunder, not in a fair fight. First check, 60 games:
  the first does; the second had named the place of 117 of 136 lopsided battles beforehand.
- **Kill the fast units first.** Without tanks and fighters, Germany's infantry rebuilds too slowly
  to threaten anything, and it is contained.
- **Units far from home are worth more dead**, since replacements take turns to arrive.
- **The best defense is sometimes a strong offense.** Trading infantry one for one to take a forward
  territory is good for the side that can retake it.
- **Minimum, strafe or heavy, nothing in between.** Take a territory with as few cheap units as
  possible, because they will be wiped out; or fight a round or two and pull back; or go heavy to hold
  it. Where the front opens up (Africa, large maps) the minimum is about three infantry, so one can be
  lost and the rest still spread out.
- **Holding means overwhelming.** This is where the tank stack goes: whatever attacks it should die in
  the first round, losing everything for about a tenth of ours. Hold where the stack threatens the
  most next turn, such as Eastern Europe and sometimes Ukraine.
- **Check every army group against the enemy's largest possible attack**, so none is lost by surprise.
- **Don't strand tanks.** A won battle that leaves lone tanks in front is a good trade for the enemy.
- **Three attacks spread too thin lose all three.** Pick the ones that make our factories safe, so
  they can build units for the counterattack.
- **Infantry first, but not only infantry.** A stack needs about one artillery, or a support fighter,
  to have any combat power. Hard goes too far the other way: it buys artillery to defend with.
- **Going from capital to capital is a good path only if it can be paid for.** A landing needs 2 to 3
  times the defender's income, about 4 over a distance like Japan to the US. The navy that sits off
  the coast is paid once; transports go on costing, since their price never fights. With a foothold
  and factories on it the need drops to 1:1. The US often wins Germany first that way: fleet, Spain or
  France, factories, then units that match Germany's while planes and transports keep coming.
- **A naval power thinks in this order:** first win the sea, then decide where to land.
- **A naval race is won by one turn.** Even fleets trade evenly; one step ahead wins almost everything,
  and the loser can't save up enough to catch the survivors plus their reinforcements. So the fleet is
  a one-time cost, unless the enemy keeps racing; then match what it builds, with planes and a few
  destroyers against submarines. By simulation 60 destroyers against 50 win 98% of the time and gain
  126 TUV; 50 against 50 gain nothing.
- **Winning the sea means winning an area, not every ocean.** A fleet that chases ours is seen first.
  We build planes each round and pull back toward an ally; when it arrives far from home, without
  reinforcements, our fleet, the ally's ships and three or four rounds of new planes destroy it.
  Planes are the cheapest strength and hit points at sea, so fighting near someone's land favors them.
- **Several countries together are strong on defense and weak on attack.** They defend as one and
  attack one at a time. A few US ships beside the UK fleet can turn the odds. On land such stacks lock
  in place, since nobody can leave without exposing the others; fleets suffer less from it.
- **Judge a sea battle by its expected TUV swing first, then the odds.** For a fleet of ours that can be
  attacked, a swing of -20 for the attacker is fine; at +5 don't let the battle happen. Naval defeats are
  decisive, so the attacker's odds shouldn't pass 20 to 30%. At 50:50 the swing must be negative for the
  attacker, so that a lopsided result goes our way.
- **An even sea battle is decided by movement.** Japan may take 50:50 against a US fleet off Japan, never off
  the US coast: if everything dies, the US has new ships there next turn and Japan has lost the travel.
- **A naval power that loses its fleet has lost the game.** Losing it is sometimes unavoidable, but
  never by scattering ships or leaving them open to planes one by one.
- **Build a navy only where it will live or can get away.** On World at War ANZAC saves up two carriers
  and three fighters, then Yamamoto's main fleet sails down and sinks everything for some battleship
  damage. That is over 50 TUV for nothing.
- **Count what the enemy has in range before parking a fleet.** It is a simple sum. If the odds are
  close, one more destroyer or fighter decides between a narrow hold and a disaster. Ask what the zone
  gains: if two zones threaten the same coasts, take the safer one, near home and its new ships.
- **An ally's plane on the carrier is part of the fleet.** It must not fly off before the enemy moves.
- **A lone transport may be bait.** Park it unguarded where the bomber that sinks it can only land on
  ground we take next turn: a transport for a bomber is a great trade. Don't tie a destroyer to it.
  One destroyer is no real escort: a bomber sinks both without loss 57% of the time, and dies 43%.
- **A destroyer ahead of the fleet blocks submarines**, but it is usually lost, so only for a zone we
  really want.
- **A ship is with a main fleet, or in water nothing can attack.** Anything between invites a cheap
  attack: a stray transport pulls a destroyer to it, and the pair is a better target than either.
- **One main fleet while the race is on.** Splitting is for a power that is far ahead in income, or that
  attacks someone without a navy: Japan against China may spread out to cover its transports and take
  more ground. Only a very large map such as World at War gives a real reason for two main fleets.
- **After winning the sea, twist the knife.** One round to settle the lead, then everything goes into
  land attack power, threats and income. What is taken overseas then can't be taken back without the
  sea, so the shift is permanent.
- **The target is economic damage or a kill, never islands as such.** The UK wants France, or Italy to
  knock it out; if neither works, Africa, which is income too. Threatening Italy and Germany at once
  spreads the Axis. Japan's islands fall first to a winning US because they lie on the way: they are
  strategic, or a by-product of its transport chain toward Japan.
- **A unit that does something beats one that sits.** Not by trading it away and not at the cost of the
  main goal. When all else is equal, use it: a US fleet crossing a safe Pacific spreads out to take as
  many islands on its way as it can, instead of staying grouped.
- **A carrier gives an ally's fighters extra reach.** The UK carrier sails on the UK's turn, and the US
  fighters on it then start from there. Use it, and count it when asking what the enemy can hit.
- **Battleships suit the side that already dominates.** Their free hit keeps a sailing fleet whole, but
  they are too expensive for winning the race.
- **Enemy planes decide where a fleet can sit.** If Germany keeps enough of them, a fleet in the North
  Sea is dead or too late, and a good UK goes for Africa instead of Europe.
- **France when Germany is weak, else Africa.** A landing that Germany throws out cheaply every turn loses
  the war for the UK, however good each single landing looks.
- **Planes multiply other forces or hold the sea.** Beyond that they are too many.
- **The landing multiple can be calculated.** Against 2 infantry and 1 fighter (16 PUs) the attacker
  brings infantry, artillery, a fighter, a carrier for it, a transport and a destroyer to take hits
  (45 PUs), so about 2.8 times, and more for the turns at sea. Once the fleet is strong enough only
  troops and transports remain, about 2 times. A foothold where troops can gather saves the transports.
- **Japan usually keeps a spare transport or two to pick up islands**, beside its main plan.
- **The side that can react faster has the edge** (OODA loop). Tanks and other fast units answer what
  they see, which is one more reason to kill them. A defender at home places units a round or two
  before a fleet arrives; the attacker who turns back loses two rounds sailing.
- **Large maps show the same rules more clearly.** On World at War such moves have to be planned a
  turn or two earlier. What is learned there holds on small maps, with less time. So a rule should hold
  on World at War first; a plan such as "Germany first" or "Japan first" fits only simple maps.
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
- **A plane with nothing to do goes into some battle, unless its movement is better spent flying to where it
  is needed more.** The battle must carry no risk for it: cheaper units ahead to take hits, no AA gun, a
  safe landing. Then bad dice matter less. In case 5 Japan landed 2 infantry on Hawaii while 4 fighters on
  carriers in the same sea zone did nothing. Fighting and flying far compete for the same movement points,
  so compare the two; a bomber with a raid in reach has something to do.
- **Bring something cheap to lose.** Infantry on land, destroyers and submarines at sea take the hits,
  so planes, tanks and big ships survive. The usual attack on one ship is a destroyer with a bomber
  or two fighters.
- **Air is leverage.** It adds firepower to a trade at almost no cost. A power wants one plane per
  territory it trades each turn (often 4); the side without planes sends 3 land units where the other
  sends 1. Keep armies out of reach of enemy air, or make them small.
- **Retaking a territory costs an ante.** Each needs a land unit every turn: one with a plane, or two
  without, to be nearly sure against one infantry. With four neighbors to retake, Moscow pays 4 units
  and needs 4 planes; without planes it pays 8 or more. Russia usually falls because these trades
  drain more units than Moscow has left, but retaking nothing loses the income race.
- **The balanced army**, for an offensive push: per 8 infantry about 2 to 3 artillery, 2 to 3 tanks,
  2 to 3 fighters and 1 bomber. It is a compass, not a rule: short of planes means buy planes, enough
  planes means buy tanks or other land units. Infantry in place of the dear units gives up attack and
  mobility for hit points; only infantry leaves no counter-punch, and then defenders die retaking
  land. In a big attack AA guns make planes a risk, worth it only when the battle is.
- **Never give away a fighter on defense.** It belongs in a front territory only if that will hold.
  Germany put four alone in Western Europe and lost them all: the worst unforced error of eight cases.
  Four infantry there and the fighters in Germany would have been bait with a counterattack behind it.
- **Ships stay together.** A lone ship or a spare transport within reach of a bomber is a blunder. A
  carrier always has fighters on it; without them two destroyers are the better buy.
- **Movement is a resource, and so is time.** A unit is worth its price plus the turns it needed to get
  there. Movement not used is lost: tanks stranded on Sardinia, infantry waiting on an island, troops
  left aboard a transport beside an island they could take. Threat projection measures part of it. A factory
  in captured France cuts the way from the US to Germany from 3 turns to 1, which often decides the
  game; making the enemy travel far is a gain too.
- **Keep an attack vector.** Pick a direction and keep feeding it, because each turn of travel along it
  adds value and turning back wastes it. Japan's is Asia toward Russia and India: islands and Japan
  feed Asia, and troops already in Asia drive deeper. Taking them back to Alaska, which has no next
  target, wastes their travel and the transport's load. The islands, Hawaii too, are fine on the way.
- **A fleet gains something with its move every turn.** Dan, playing the US: "movement points are a resource, I'm
  going to use it and not lose it". Standing still or pulling back wastes the turn unless it saves the fleet.
- **A unit's value has several dimensions: PUs, the factory slot, and movement.** Don't convert one into
  another. Movement points are a budget: so many per unit and turn, and what isn't used is gone. A unit on
  an island loses them every turn, a tank there loses twice as many. Ask where to spend them: three
  points toward South Africa or three toward Moscow.
- **Every unit should move every turn.** Leaving a unit that could have moved is a blunder, like a person
  forgetting it. Ending up with units that have nowhere to go is bad play earlier, sometimes a blunder too.
- **Go where new units add value to the ones already there.** A stack that only sits and defends isn't well
  used. If a few more units let it move, the gain is the whole stack, not just the few. So the best
  direction, or enemy, is the one where our additions wake up the most units we already own.
- **Reach each objective with the least cost, movement included.** Units already in Africa go on taking
  Africa; sending more there is seldom worth their movement. Between moves with about the same result in
  PUs, movement breaks the tie. Slots are sometimes scarce and sometimes plentiful, time is always scarce.
- **Focus wins; splitting the US loses.** Put its purchases in one ocean. Two carriers and two fighters
  bought for the Atlantic, where the UK already ruled, were what the Pacific fleet lacked two turns later.
- **Making the enemy respond is almost winning, and so is being able to ignore them.** Forcing a power to
  turtle is the second best thing to taking it. Ignore a threat without transports, troops and the
  navy for a real invasion: two Italian warships off the US can't take anything.
- **Never allow a battle without a trade.** Don't place units that will die for nothing; any other move
  is better.
- **A fleet that can't stop a landing shouldn't die in front of it.** The troops land either way, and only
  the bombardment changes. Sail on, threaten the enemy's home, and let planes and infantry hold the coast.
- **With the sea won, a fleet has three jobs:** protect transports, bombard, and carry fighters to land
  battles. Warships beyond that do nothing.
- **An even sea battle favors the side closer to home.** Off Japan the US loses two turns of sailing and
  Japan one, and the Axis wants the time.
- **A fleet beside an island it owns is at its strongest.** The transports are unloaded, and planes stand
  on the island as well as on the carriers. Iwo Jima full of fighters makes Japan turtle.
- **Always unload where land can be taken.** The troops board again next turn at no loss, and the enemy
  has to spend time taking the island back.
- **Minimize losses when trading a territory that won't be held.** Dan's main lesson of the eight cases, and
  the easiest rule: 3 infantry and planes, not 1 infantry and 3 tanks. Send infantry, some artillery, and planes
  that fly home. Tanks add hardly any defense for their price; they belong where they can reach several
  targets. The loss should be the least possible, not merely affordable: 1 infantry and 3 tanks are
  18 TUV, 3 infantry 9 for the same effect. The tanks may kill one more unit when they die, so they
  still cost almost 10 TUV more. This doesn't matter when going heavy or strafing.
- **One infantry or two is decided by what the capture is worth.** Against one infantry, an infantry and a
  plane risk the capture: at worst infantry for infantry, at best the territory. Send the second when
  the land matters, as good income or because it blocks movement. With a fighter, one infantry captures
  54% of the time and two 93%, for about 2.5 TUV more. So the second pays from roughly 4 to 6 PU, our
  gain and the enemy's loss together; a third doesn't.
- **If two places can't both be held with infantry as the losses, hold one.** The other gets nothing, or
  one or two infantry as bait; more is a target worth killing.
- **A doomed fleet is spent, not parked.** Bombard for land battles, or block a sea zone each turn: a
  cruiser in sea zone 13 keeps the US out of the Mediterranean.
- **When a place will be lost, lose the minimum.** As in poker: after taking Moscow, Karelia needed one
  infantry or nobody, not two tanks and two allied fighters. One infantry makes the enemy commit
  something, two also threaten what is next door. Fighters never defend land that falls: they are
  strategic, and losing them costs naval power and a turn as well.
- **Judge a sea attack after the counterattack.** A fleet of 98 TUV that attacks 82 gains 14 in the battle
  and loses the 16 it had too much on the way back. The attackers should be worth less than the
  defenders and still have more hits and firepower: destroyers, fighters, bombers. Carriers attack
  poorly and stay behind.
- **A fleet stands where it reaches something.** With no transports of its own and no enemy ships in reach, a
  strong fleet does nothing, however safe it is. One zone over the UK fleet would have threatened Italy
  from four sea zones. Compare the zones by what the fleet can hit from them next turn.
- **How much a tactical loss may cost.** A swing of -1 or -2 is fine if it draws a plane away or opens another front,
  up to -4 can be tactical, and beyond that whole units are lost for nothing. One infantry on one
  transport into France is about -1; three transports without an escort are -21.
- **Open more fronts than the enemy has planes.** Planes make trading land cheap, so a power wants about as
  many as it has territories to trade. Each extra landing makes Germany send land units instead.
- **Italy guards the rear.** It retakes France and shields German stacks, so German units can attack.
- **Trading UK units for German ones helps the Allies,** even at 50:50, above all for planes: Germany has
  to attack, and allies stack only in defense. A German unit also does two jobs, attacking Russia and
  holding off the UK, so losing it hurts both. And the UK can only help defend Russia with a transport
  chain or planes, which is expensive, so its PUs do more by drawing out and matching Germany's.
- **A new factory is for when the forward ones are full**, and never behind them: units from Eastern
  Canada still need a transport or a turn of flying.

## Attacks

| Idea | From | Status |
|---|---|---|
| Add the threat an attack removes to its score | Dan, Dec 27 | **built**, branch `proto/threat` 66e1b08705. Russia R1, 20 games: alone it changes little, still never both Ukraine and Baltic |
| Let border guards attack when an idle unit next door can replace them. Beta holds back one unit per border territory before it attacks; on Russia R1 it picked both Ukraine and Baltic in 40 of 40 games and always dropped one for lack of that infantry | Dan's review of game 1 and its logs, Dec 27 | **built** on the threat score, branch `proto/guards` e53d36ec2e. Russia R1, 20 games: both attacks in 20 (main 0), and TUV +3.7% ±3.4 at round 3, +3.9% ±3.5 at round 4 against main. Full games, 120: against main no loss and no clear gain (TUV +0.7% ±1.3 at round 3, +1.8% ±3.2 at round 8; production +2.7% ±4.2); without that score the second attack is worth about zero and was saved in 4 of 12 tries. Also in `proto/combo2` b8e3849f50 |
| Give up a cheap attack when a more valuable one is dropped for lack of units. Without the 65% capture rule, Beta added Norway and then dropped an almost empty Berlin in 7 of 20 games | positions runs, Dec 27; Dan's "three attacks spread too thin" | **built** on everything above, branch `proto/combo3` 2cec1ab104. Russia R1, 20 games: both attacks in 20, TUV +3.6% ±3.0 at round 3, +4.6% ±3.6 at round 4 against main. Takes both the nearly empty London and Berlin in 9 of 10 games each (main 2 and 9). Full games, 120: no measurable difference from main (TUV -0.2% ±1.2 at round 3, +0.4% ±3.2 at round 8; production +0.7% ±4.4) |
| Count relief for an ally, so the UK values killing a fighter that threatens Russia | Dan, Dec 27 | **built**, part of the same branch |
| Price the threat by a real defense estimate per territory, less where a counterattack is cheap, instead of fixed weights (factory 1, other land 0.25) | Dan, Dec 27 | **idea**, next step if the first version helps |
| For each target compare the minimum, the strafe and the heavy hold, and take the best | Dan, Dec 27; also husky81's Commander | **idea**. Beta strafes already; `proto/october` adds cheaper units in trades and enough units to hold |
| A stack that holds a capture is overwhelming, not just enough, and stands where it threatens most | Dan, Dec 27 | **idea**. `proto/october` does the opposite: it adds the fewest units with which a capture holds |
| Threat score, cheap trades, support fighter and artillery together | Dec 27 | **built**, branch `proto/combo` 5f64f8ec43 |
| Don't drop low-value attacks near the capital in defensive stance; that is when killing tanks matters most | code reading, Dec 27 | **idea**; the threat score lifts some of them above the cutoff |
| Predict which enemy fleets an ally will sink, and plan as if they were gone (Russia R1: the UK sinks the Baltic fleet in 19 of 20 games) | Dan, Dec 27 | **idea** |
| Choose light or heavy when capturing, by whether the territory can be held | Dan, Dec 27 | **idea** |
| Prefer attack sets that leave our factories out of reach next turn | Dan, Dec 27 | **idea** |
| Don't leave lone tanks in front after a win | Dan, Dec 27 | **idea** |
| Allow cheap trades again: Beta refuses an attack that captures under 65% of the time, even at 90% to win (1 infantry and a fighter against 1 infantry) | October's list and code reading, Dec 27 | **built**, branch `proto/trade`; a suspect for the gain lost between Oct 31 and Nov 8 (#15159), but Nov 3 has it and is only slightly below Oct 31. Russia R1, 20 games: no change in the attacks. Position sealion-take: London taken in 8 of 10, against 2 of 10 with the rule |
| Look again at calling off an attack after one bad round (Russia R1, Baltic) | game review, Dec 27 | **idea**; retreats in round 1 were 2 of 20 games for Beta, 5 of 20 for Hard |
| Land one infantry, not a tank and an infantry, on a territory that is empty and can't be held | Dan's review of game 4, Dec 27 | **built**, branch `proto/no-waste` 021c8d1fc0. In the Russia R1 position the UK now lands one infantry in 20 of 20 games; no measurable gain by round 4 (TUV +2.2% ±3.4, both `no-waste` changes together), full games playing. Cause: a transport always loads its strongest cargo (`ProTransportUtils.getUnitsToTransportFromTerritories`). UK round 1 did it in France in 40 of 40 games |
| Send each plane where it adds the most, not where the win chance is lowest | Dan's review of game 4, Dec 27 | **built**, branch `proto/no-waste` b5ab1436aa, scored with the row above: a plane its attack wins without goes where it gains at least 1 TUV, or stays out. UK round 1 sends bomber and fighter against one fighter in Morocco in 40 of 40 games. With the change the bomber goes to sz5 in 19 of 20. By simulation the bomber adds 0.8 TUV there and 3.3 against the fleet in sea zone 5, where a fighter was lost in 10 of 40. Full games, 120 against 120 of main: no worse, TUV -0.2% ±3.2 and production -1.4% ±4.3 at round 8, score -2.9 ±4.5 |
| Add a destroyer to air attacks on ships, to take the hit | Dan's review of game 4, Dec 27 | **idea**. US round 1, sea zone 53: +1.5 TUV by simulation with the destroyer from sea zone 44 |
| Bomb with a bomber that has no better attack, also past an AA gun | Dan's review of game 4, Dec 27 | **idea**; today a bomber is only moved from a won attack to a raid on a factory without AA |
| Judge a set of attacks by the chance that all the needed ones win; today each is tested alone. Russia's three round 1 attacks all win 35% of the time with dice, 69% in Low Luck. Use it to choose between sets, not to attack less | Dan's "three attacks spread too thin", strategy review, Oct 26 | **idea** |
| Give enemy transports extra worth as targets | forum and strategy review, Oct 26 | **idea**, could join the threat score |
| Count objectives and victory cities when deciding whether to retreat, and in bids; `ProRetreatAi.captureValue` knows only production, factory and capital | October notes | **idea** |
| Weaken any blocker for an ally's next move ("can opener"), not only capitals and factories | forum | **idea**, partly in main |
| Ask of pins together whether one stack can cover every threatened place | strategy review, Oct 26 | **idea**, large; simple pins were neutral in October |
| Use the estimate of fighters shooting at escorts when choosing raids; respect the LHTR damage limit | October notes | **idea** |
| Base and branches: one big stack one space out, new units keep flowing to it, the territories beside it get secured, then it steps forward | Dan, live game, Dec 28 | **idea**; its test: the base steps only once its branches are secured |
| Cheap holders: one infantry takes a branch and is meant to die, as long as nothing valuable stands behind it (it stops land units, not planes) | Dan, live game, Dec 28 | **idea** |
| Branches as a tax: a base with five neighbors costs the enemy units every turn to retake them, about two infantry each, or one with planes | Dan, live game, Dec 28 | **idea**; count: 1 infantry against 1 captures 25%, 2 infantry 68%, 2 with a fighter 93% |
| Value a captured factory by the turns it saves the queue | Dan, live game, Dec 28 | **idea** |
| Value a threat: prefer the move that makes the enemy add the most defense, ships and transports counted; threaten two places one army can't both cover | Claude, on Dan's movement rule, live game, Dec 28 | **idea**; not discussed on its own |

## Purchases

| Idea | From | Status |
|---|---|---|
| At least one artillery in an infantry stack; eg 3 infantry become 1 artillery and 1 tank | Dan, Dec 27 | **built**, branch `proto/arty` 462e439d51: one swap a turn, only when nothing bought supports the stack and it still holds |
| A support fighter for powers with a land front, to make trades cheaper | Dan, Dec 27 | **built**, branch `proto/fighter` 6aca45d6c2: buys one when it owns none, the capital holds and enemy land units are within 3 territories |
| Count the attack bonus artillery gives when upgrading infantry with spare PUs | code reading, Dec 27 | **idea**, partly covered by the artillery branch |
| A stack of troops is a mix: infantry to take the hits, artillery and tanks to hit with | Dan, Dec 30: the balanced army is about the stack, "probably the wrong algo for buying" | **measured, small gain left**: 120 games of `together-3`, front stacks after each own turn. About 13 a game, 77% are at least half infantry and artillery, and stacks of 5+ infantry with nothing else are rare (0.5 a game). Tank-heavy ones: 3 a game, 27% get attacked, 5.9 TUV a game lost net. Infantry stood next door in cases worth 2.2 of that; mostly the infantry had died in the attack that took the land. No rule built. Next try if wanted: infantry follows tanks into land they just took |
| Enough factories keep a stack from being all tanks; sometimes a fighter balances it too | Dan, Dec 30 | **the factory half is true and built** (triplea PR 15686): in `together-3` on ww2v3-1941, tanks are 69% of the land units Germany buys in round 4 with one factory, 32% with two, 20% with three. **The fighter half is built, no worse and no gain shown** (240 games: TUV gap -22 ±40 at round 8, but +14 ±65 in the 66 games where it fired): Germany buys almost no fighters, so `feat/ai-mix-a-tank-stack` 39a75b7bc5 swaps, once a turn and only when the slots run out, 4 tanks for a fighter and 3 infantry (same slots, same PUs), up to one fighter per 4 infantry |
| Buy toward the balanced army: per 8 infantry 2 to 3 artillery, 2 to 3 tanks, 2 to 3 fighters, 1 bomber; what is most short comes first, once the defense holds | Dan, Dec 27 | **built and played, worse**: second version `proto/army-mix-2` ab3800eb58 on the opening build, 120 games of 8 rounds against main: TUV gap -27 ±22 at round 5 and -53 ±40 at round 8, production -11 ±6. It does what it says: at the start of round 4 Germany has 23 infantry, 7 artillery, 7 tanks, 4 fighters (main 19, 4, 15, 3). WW2v3 1942 loses most, on both sides. The builds that time purchases by arrival cut Germany's tanks too and didn't gain either. Open: is the compass only for the stack that makes the push, while a front 2 to 3 moves from the factories needs the tanks? First version, `proto/army-mix` 67c6b98caa: swaps in artillery until army and purchase have about 2.5 per 8 infantry, and buys at most one plane a turn while it has fewer than the defended territories it can trade. No bombers yet, and a rich Germany with few slots still buys mostly tanks. Beta bought little artillery because its land attack choice ignores the bonus artillery gives. Measured at the start of round 6, 60 full games a side: Beta's Russia owns 0.6 artillery, 1.3 tanks and 0.4 fighters per 8 infantry, 16 Hard's 2.4, 1.5 and 0.3; Beta's Germany 0.7, 4.2 and 0.9 against 2.2, 4.3 and 1.1 |
| One plane per territory a power trades each turn, instead of one fighter in all | Dan, Dec 27 | **building**, with the row above; extends `proto/fighter`. Not more than that: too many planes was the bug of November |
| Place the artillery where it can join next turn's attack, the tank further back | Dan, Dec 27 | **idea** |
| Don't buy a factory because PUs outrun the slots when ships or planes could use them | Dan's review of game 4, Dec 27 | **built**, branch `proto/no-slot-factory` 81a5916e78, the rule switched off. Russia R1, 20 games as the Allies: TUV +3.5% ±3.2 at round 3, +5.1% ±3.9 at round 4 against main. In 120 full games no clear difference: TUV -0.1% ±1.3 at round 3 and +1.3% ±3.3 at round 8, production +2.7% ±4.3 at round 8. The UK still buys one in India in 14 of 20 by the older rule. The rule (#15226, Nov 8) compares PUs with slots times the average land unit cost, so it ignores ships: the UK bought a factory in round 1 in 60 of 60 games of the Russia R1 position and nearly always another in round 2, at 15 PUs each, in India, South Africa, Eastern Canada or Borneo. It came in between Nov 3 and Nov 8, when part of October's gain was lost |
| Buy ships and planes for one ocean, the one with the race on, and none where an ally already rules | Dan's review of 8 cases, Dec 28 | **no worse**, `proto/one-ocean`, played with the three older fleet rules as ee19bc4154: -0.1% TUV ±2.9, +0.1% production ±4.0, +0.4 points of win rate ±4.0. Weak spot: the Axis on WW2v3 1942 wins 21 points less ±13. On top of the plane rules (87b4bacba8) it was **worse**: -3.3% TUV gap ±2.9, -3.0% production gap ±4.1, -5.6 points ±3.9, while the three older fleet rules without it (7dad9c199a) stay level at round 8 (-1.1% ±2.7, -2.5% ±3.8). The British lose more ships defending and the US fights fewer land battles: nothing uses the ocean once it is picked. Two details were missing, fixed in `proto/ocean2` f88dc8688e: ruled waters still need escorts for new transports, and only fleets within two turns are a race (three turns span an ocean, so the US bought ships and nothing to land). 240 games: level on both gaps against the plane rules, -1.4% TUV gap ±2.3, -0.6% production gap ±3.2, but -5.8 points of win rate ±3.4 (-3.5 ±3.3 against main before them). Not shipped, scenarios next |
| Never place units where they die without a trade; ignore enemy ships that can neither land troops nor sink our main fleet | Dan's review of 8 cases, Dec 28 | **no worse**, same branch |
| Buy a carrier only with fighters to put on it, and place it with the rest of the fleet | Dan's review of game 4, Dec 27 | **idea**; mostly right already, sea zone 7 in 39 of 41 purchases |
| A US factory in France once it can be held | Dan's review of game 4, Dec 27 | **idea** |
| Buy planes to match the number of territories traded each turn | Dan's review of game 4, Dec 27 | **idea**, extends the support fighter |
| Switch "don't get cooked" (cheapest capital defense when the enemy strikes first) off on WW2v3, or limit it. October: -22 ±17 nElo on WW2v3 1941, +43 ±33 on LHTR; main applies it everywhere | October notes | **idea**, cheap to test |
| Count an enemy's saved PUs in the capital clock; a hoard looks like one normal income | code reading, Dec 27 | **idea** |
| Limit enemy buys in the capital clock to what the factories can place | AI session, Dec 27 | **built**, draft triplea PR 15653; full games queued |
| Script Germany's opener: 3 to 4 tanks in round 1 as a threat, two rounds of infantry, then only fast units | Dan, Oct 26 | **idea**; October's opener scripts gained 25 ±13 TUV for Russia |
| Don't buy units for a stack the enemy can kill. If it can only strafe the stack, pad it with infantry | Dan, Oct 26 | **idea** |
| Fit the strength estimate to the battle calculator; one margin of 1.2 serves 5 units and 50 | strategy review, Oct 26 | **idea**, can be checked offline |
| Look for more purchase checks that read the real board while planning on the simulated one; that kind of bug gave October's two biggest purchase fixes | October notes | **idea** |
| Don't repair damage where the slots aren't needed | forum, October | **idea** |
| Score support units such as headquarters by what they give, also to AA guns | forum p81500 | **idea** |
| Look at Classic round 5, where the UK bought tanks for London and no transports, and Oztea, where Germany spent 65% on planes. Both codes changed since; kata `classic-r5-british` and `oztea-r9-germans` | forum, Nov | **idea**, replay first |
| The US buys no transports on No Man's Land Navalland, so its infantry stays home | AI session, Dec 22 | **idea** |
| Buy for the arrival date: infantry and artillery first, tanks timed to meet them, the late choice made once the enemy has answered | Dan and Claude, live game, Dec 28 | **built three times** as Hard Q, branch `triplea-hard-q` 271630513c, 60 games each: behind by round 5 (TUV gap -45 ±28, -9 ±33, -24 ±35), though it takes Moscow in 9 of 10 plays (main 3 of 40). Not shipped. Likely missing detail: its rule that buys the deciding tanks first also fires for a defending Russia, which then buys 1 infantry fewer a turn. Untested: only the cap on tanks without infantry cover, only for the attacking side. In a one-lane count over 4 steps, slow units first and then tanks is never behind and leads from turn 5; Germany bought 35 tanks and 3 infantry in rounds 2 to 5 |
| Losing well: when a front can't be matched, buy hits, delay, take what still pays; note per map which countries are meant to fall (France on World at War) | Dan, live game, Dec 28 | **idea**; retreat or fight is part of it |
| Spend everything before the capital falls: the captor gets what is left | Claude, live game, Dec 28 | **idea**; unverified per map |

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
| Count what an addition unlocks: the units of ours on that side that are stuck defending now and could advance with it. Use it to choose the enemy, the front to reinforce and where to place | Dan, Dec 28 | **built** for choosing the enemy, `proto/one-enemy` 02ca36225c: turns of income until a landing sticks, plus our own stuck TUV set free, and it sticks with its choice (switches 1.10 -> 0.52 a game). Not played yet, waits for a sound fleet base. October's rule that put spare units where they tip a front lost on held-out games (`ideas-october.md` 2.5 row 14), but it didn't count the units set free |
| The US picks Germany first or Japan first and sends everything there: Germany if it got hurt in the Pacific and Japan has not invested in Asia, Japan if Japan bought factories and left a strong US fleet | Dan, Dec 27 | **idea** |
| Japan reacts to the US plan: grow fast in Asia and take India when the US goes to Europe, stay ahead at sea when it does not | Dan, Dec 27 | **idea** |
| Japan's round 1 factories are a bet on the US going to Europe; 30 PUs is almost a carrier with two fighters | Dan, Dec 27 | **idea** |
| Leftover transports go to the "safest" sea zone even if it isn't safe, and no warship goes along (`ProNonCombatMoveAi`). October lost about 36 TUV a game to it on Revised; the forum's most common complaint about ships | October notes | **idea**; buying escorts failed (-28 ±39), moving them was never tried |
| Count own and friendly ships one zone away when buying a fleet; ignoring them decides 22 to 27% of Japan's turns | sea session, Dec 27 | **idea** |
| The buying order protects a sea zone first and can leave nothing for transports | sea session, Dec 27 | **idea** |
| Limit the rival's next fleet to its factory slots (`ProPurchaseUtils.findBestFleet`) | sea session, Dec 27 | **idea** |
| A bid pays for transports and then drops them, since only the cargo is added to a bid's sea zone | sea session, Dec 27 | **idea**, bug; the fix changes the AI's bids, so measure it |
| Free carrier deck counts allied carriers but only our own planes | October notes | **idea**, bug |
| Buy a carrier once there is a set number of fighters, or enough to fill it? | question to Dan, Nov 2 | **idea**; Dan, Dec 27: a carrier always has its fighters |
| Count carrier planes in a strike when their carriers can follow to catch them | live game, Japan round 3 | **built, held back**: 97bde7e16e (strikes, and carriers that sail to planes without a deck) on the opening build. The rescue alone is worse over 240 games of 8 rounds (production -6 ±5 at round 8): it moves carriers for 1.6 planes a game while only 0.3 crash without it. **The rescue works once it only acts when needed**: 9d0da42291 plans as usual and rescues only planes that plan leaves without a deck, 11 turns in 120 games. Crashed fighters 9 instead of 33 to 43, board no worse. The strikes add nothing measurable on top. The case it came from: Beta counted 3 of 7 planes and gave up a strike that wins 100%, +28 TUV (checked in the engine). Scenario draft: `japan-strikes-the-lone-carrier-group` |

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
| Try a smaller garrison before giving up a factory, and count what the land earns in its worth | garrison check, Dec 27 | **idea**, not urgent: Hard Beta now holds the rebuilt positions in 9 and 10 of 10 |
| Garrison rich land without a factory that only a landing can reach, such as Paris on Axis Ascension (12 PUs) | forum p81473 | **idea**, changes play on every map: Dan decides the approach |
| Count enemy armies that attack in turn also outside capitals and factories | October notes | **idea**; nobody showed it costs games |
| Look two turns ahead for the capital only from round 5 or when enemy stacks are one move away | October notes | **idea**; the general version turtled |
| If a copy of the board fails, the planner treats all attackers as dead, or an enemy as harmless, without a word (`ProSimulateTurnUtils`, `ProBidPlanner`) | code reading | **idea**, bug, never seen in a game |
| End-of-turn guard: price each stack against the enemies' best replies after the noncombat moves, then cover it, pull back or leave one infantry | Dan and Claude, live game, Dec 28 | **building** as Hard Delta. Offline on one game, flags of 4+ TUV on Beta that were attacked expected 165 TUV and cost 158; each enemy unit attacking once keeps every real hit and halves the false flags. Flags alone aren't blunders: it must weigh what the position gains |
| Allies in sequence: one enemy's capture gives the next one's planes a landing place | Claude, live game, Dec 28 | **idea**; the one costly miss of that detector (Yunnan round 4, 25 TUV) |
| The most the enemy could send two or more turns ahead, per front | Dan and Claude, live game, Dec 28 | **dropped**, failed offline: says the same every round, and wrongly that Russia can't hold in rounds 4 and 5. It needs what each side must keep on its other fronts, or what is really on its way |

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
| **Attack vectors in movement:** each power keeps a direction toward enemy factories, and a move counts by the turns it brings a unit closer. Units on islands go to the front, units at the front aren't shipped away | Dan, Oct 29 and Dan's review of 8 cases, Dec 28 | **built**, `proto/attack-vector` fdb2c7238f: TUV shipped off the land route 8.4 -> 6.3 a game in replays, island garrisons still sit idle. On the plane rules (024a22f2c8, 120 games) it is **no worse**: -0.1% TUV gap ±2.8, -0.2% production gap ±3.8, +0.6 points ±3.9. But it hardly acts: no kind of movement changes beyond chance. What is lost most is units that could have been shipped and sat idle, a game: US 70 movement points, Japan 49, UK 22. So the missing detail is transports, not direction. October's version (`ideas-october.md` 2.5 row 14) was paused: it steered purchases and placement, which were already concentrated, while the gap was in movement |
| **Split spare land units per branch:** every enemy territory next to ours is the entry of a branch, worth the income behind it over five rounds (one territory deeper each round) and costing twice the defense that can stand in the entry. Branches are served by income per strength, each in full or not at all, with the nearest cheap units, three at most; the rest still go to the most valuable territory in reach | Dan, Dec 29: "the different routes along the graph are paths, weighted by income, and you want to maximize coverage of that graph"; "considering it per-branch seems to be the key" | **built, parked, not pushed**: triplea branch `proto/branch-split` cf83619cb9 (local). Map tests show it doing its job: an infantry next to undefended enemy land off the main route stays there, where plain Hard walks it back to the stack. In 120 games against origin/main ab16c63 it is **no worse**: round 3 TUV gap -0.5% ±1.3, production gap +0.6% ±1.9, +3.3 points ±4.6. But it hardly acts. Four six-round games with the log: with two turns of reach, 535 of 812 open branches a turn had no spare land unit in reach, 247 were too strong for what was, 23 were covered, 7 got units. With four turns of reach and no cap a branch drew groups of 15 (Russia toward Indo-China in round 3). As built (four turns, at most three units a branch, which must cost no more than the branch yields): 14 branches got units, 21 units in all, and half of those entries were ours a round later. So side routes lack units in reach, not a rule to split them: purchases, placement and transports decide whether a branch is covered, as `proto/attack-vector` found. The probe, enemy income counted six steps out instead of two (350a577a1f), changed nothing (round 3 TUV -0.5% ±1.2, production -0.2% ±1.9) and was dropped. Dan, Dec 30: "purchases need to feed the branches, units going off to capture side-quest territories ideally move back to the main branch, or just not at all if the ROI is not attractive". Counted as built over 48 six-round games (LHTR and WW2v3 1941, 841 non-combat moves, 9,232 open branches a turn counted per power; probe lines in `proto/branch-split-probe` b6651943bd), it meets none of the three. Units: 153 sent, 3 a game, 70 of them off the main route; a round later 60 of 116 still stand at their first stop, three rounds later 42 of 72 are dead and 11 are with the biggest stack; the entry is ours a round later in 29 of 71 cases. Reach is nine land steps, so a Russian infantry in Yakut is sent for Egypt, and a Japanese one walks from India back to French Indochina for Trans-Jordan. By land purchases have nothing to feed: 38% of open branches a turn have no own land unit joined by land, 22% no own factory joined by land, 10% a factory within nine steps with every unit held for defense, 28% units in reach and none sent; of those last (1,943 in 36 games) 94% are too strong for every spare unit within four turns, 4% cost more than they yield, and 29 are held back by the three-unit cap. By sea (12 games, 1,461 branches a turn without a land link to an own factory): 71% have no own transport within one move of a landing zone, 24% have transport and cargo near and are too strong, 5% are strong enough; per side nearly half of those are ours a round later (21 of 46). So a branch is open for want of strength in reach, on land and at sea, and choosing between branches has almost nothing to decide. "Too strong" means under twice the defense that can stand in the entry |
| **Ship the units that wait at home:** where the sea is won, transports come before more warships | Dan, Dec 28 | **built**, `proto/use-the-sea` 36b2ed5b85, on the one-ocean rule: over 159 turns of three rounds each +0.7 transports bought ±0.4 and +1.6 troops landed ±1.0, TUV gap +4.8 ±13.3, idle movement no better. Transports before warships everywhere landed more but killed less. 120 games of 8 rounds: level (TUV gap -11 ±43, production 0 ±6). Next: port it with the one-ocean buying rules onto the fleet rules |
| **Movement as a budget of its own:** count each unit's movement points as spent toward an objective or lost, reach objectives with the least, and let movement break ties between moves of about equal PU result. No exchange rate between movement, factory slots and PUs | Dan, Dec 27 and 28: "I don't think we are currently valuing that, and it hurts your play"; "it's a multi-dimensional thing" | **idea**, starts with the counts of `proto/attack-vector`. Battles today value a unit by its price alone |
| Unload troops onto land they can take instead of keeping them aboard | Dan's review of 8 cases, Dec 28 | **building**, same branch |
| Idle planes join riskless battles, planes don't die where they land, and no plane defends land that falls anyway | Dan's review of 8 cases, Dec 28 | **works**, 240 games: +1.2% TUV ±2.3, +1.6% production ±3.2, +2.3 points of win rate ±3.2 against main, so no worse by the bar; TUV lost in planes caught alone 2.9 -> 1.2 a game. merged as triplea PR 15667. Follow-up (Dan): 98% certain to capture was too strict, planes only have to survive the first round because they can retreat; `proto/first-round` 52a30647e5: **worse on wins** over 240 games, -6.3 points ±3.4 (TUV gap -1.5% ±2.4, production gap -1.6% ±3.4), though hardly more planes die in attacks (+0.2 a game ±0.3). Replaying 182 of its turns finds no harm (TUV gap -0.05 a turn ±2.4, 4 of 872 planes died), so the drop may be luck; two fresh runs of each side decide |
| Ships don't leave the fleet for a small kill: count the enemy's reply at sea in full, and call a ship lost anyway only if it is lost with the fleet too | Dan's live game 2, Dec 29: a battleship went alone for a destroyer and a transport | **built, second run playing**: `proto/full-price-at-sea` 2c9da2f662, 8 of 8 replays keep the battleship with the fleet (0 of 8 before). 120 games: TUV gap level with main, lopsided losses 70 a game against 81 before it. Next: let planes take such a kill |
| Planes stay away from AA guns when land units would do | Dan's live game 2, Dec 29: Archangel | **checked, no rule**: 30 replays, planes 7.0 TUV against 6.6 with artillery instead. The artillery dies in the counter-attack, surviving planes fly home |
| Units leave a landing that is lost | Dan's live game 2, Dec 29: a lone fighter fought on | **PR 15672** (once no landed unit is left). A wider rule, leaving landed units that are lost anyway, was level in 120 games: dropped |
| Trades and captures that will be retaken use infantry and artillery when they are in reach, never tanks; planes never stand alone on land | Dan's review of 8 cases, Dec 28 | **three versions measured.** v1 (`proto/cheap-captures`) and v2 (`proto/trade2`) lose 3 to 4% TUV: they leave units out, and thin attacks then lose more planes and tanks. v3 (`proto/trade3` 97d0b55549) only swaps a tank or plane for cheaper idle land units: level with main (-2.1% TUV ±2.9), below the plane rules it stands on. The freed tanks die elsewhere (26 a game either way), and together with the attack vector (8f83dd7af1) it is **worse**: -3.8% TUV gap ±3.0, -4.6% production gap ±4.0 against the plane rules; Germany kills less in its land attacks. **Missing detail found** in the scenario `cheap-units-retake-france`: tanks are handed out before infantry when they reach fewer targets, and the check that Berlin holds counts tanks two steps away as zero, so it kept the infantry home and undid v3's swap. `proto/cheap-first` fixes both: 0 of 30 to 20 of 20 there, the opposite scenario still 20 of 20, full games tonight. Planes alone on land: **works**, see the plane rules row |
| Planes without a job join a battle that carries no risk for them, unless moving them where they are needed more is the better use of their movement. Fighters on carriers beside a landing are the clearest case | Dan, Dec 28, case 5 | **built**, `proto/idle-planes` f10edbac65, full games with `proto/lost-planes` running. Cause of case 5: `reassignSparePlanes` (triplea PR 15664) pulled the fighters out of a landing that won 92% without them |
| Leave a coast to its land units when the fleet can't stop the landing | Dan's review of 8 cases, Dec 28 | **idea**, case 2 |
| A guard against landings only where one turn's income pays for it | LHTR Axis games, Dec 29 | **works**, in the first of the stacked PRs. The old rule (a unit worth up to 3 more than the income) left one unit in Algeria for 1 PU and cost Egypt: TUV +31 ±31 against main after round 8 with luck taken out, before -33 ±32 (120 games of that seat each) |
| In land that falls anyway, leave the cheapest one or two units and move tanks and planes out, allied ones too | Dan's review of 5 cases, Dec 28 | **building**, `proto/lose-little` |
| Choose which ships and planes attack at sea by what is left after the counterattack: carriers stay behind, bombers and cheap ships go. The attack itself isn't called off | Dan's review of 5 cases, Dec 28 | **building**, `proto/sea-force` |
| Place fleets by what they can hit next turn, not only by safety | Dan's review of 5 cases, Dec 28 | **idea**, sea zone 7 against 6 in case 4 |
| Count national objectives in what a capture is worth, and in the production gap | Dan's review of 5 cases, Dec 28 | **idea**; they are on in both WW2v3 maps, check what the AI and the metric count |
| Reckless sea attacks may pay against Hard only because it over-extends when it strikes back | Dan's side note, Dec 28 | **no sign of it so far**: in 120 games Hard 16 won 198 sea battles by 20 TUV or more and Hard Beta 182. In the same zone and within a round, the winner was struck back in 27% and 25%, for 3 TUV per win on both sides. Losses after it moved on aren't counted |
| Use a doomed fleet as a blocker, one ship a turn | Dan's review of 8 cases, Dec 28 | **idea**, case 6 |
| Japan should not invade North America | Dan, forum topic 4509 | **idea**, counted Dec 27 in 120 games of 8 rounds: Hard Beta's Japan lands in 52 of 60, mostly Alaska from round 3 to 5, brings about 44 TUV, loses about 18 on land for 9 killed and seldom still holds more than one territory; it took Western United States once. Hard Beta as the US lost it in 0 of 60 |
| Count what an overseas invasion costs before going for a capital. To invade the US a power needs about 4 times its income: a navy with carriers and fighters off the coast, a chain of transports, then the troops, while the US only matches planes 3:4 and infantry 1:1. That makes UK production in India and Australia, and Russia by Siberia or China, the better targets | Dan, Dec 27 | **built**, branch `proto/overseas` 7196f57cfa, not measured yet; the choice of attacks doesn't read this value. Cause: `ProTerritoryValueUtils.findEnemyCapitalsAndFactoriesValue` pulls troops and transports harder the richer the enemy is and never counts the cost. First version: scale the pull by my income over 2 to 4 times the owner's, by length of the voyage, unless my side has a factory on that land mass, so landings in Europe keep their value |
| Calculate what each landing costs and how many turns of income that is, then pick the target: the fleet that survives the enemy planes and ships in reach, less the fleet we have; then troops and transports against the defenders at arrival, including what they place meanwhile. Too many turns: another target, as the UK's Africa | Dan, Dec 27 | **built**, branch `proto/landing-cost` 4f8e0403c5, on the sea PRs, not measured yet; replaces the fixed multiple of `proto/overseas`. WW2v3 1941: at the start the UK is drawn to Italy (6.7) and Egypt (3.6) and not to France (0); with the Germans east France is worth 57 to the UK and 46 to the US; Japan is no longer drawn to the US. The owner spends on us only the share of its income that its land fronts leave |
| Let the UK choose between Norway, France and Africa by way of Morocco: France only if Germany is too weak there to throw it out | Dan, Dec 27 | **building**, part of `proto/landing-cost`. Counted in 60 games of 8 rounds: Beta's UK lands 62 TUV a game in France, Germany and the Low Countries, and 86% of those captures are retaken by the next round; Norway and Finland 11 TUV and 37%, Africa 5 TUV and 12%. Hard 16's UK does the same (60 TUV, 91%) |
| Buying the fleet first ignores an enemy that has planes but no warship (`purchaseFleetFirst`, triplea PR 15654), such as Germany against the UK | code reading, Dec 27 | **idea**, covered by the row above if it works |
| Give a landing its phases: fleet first, once; then a foothold near the target; then a factory on it; then troops at 1:1 | Dan, Dec 27 | **idea**, needs a plan over several turns; the sea PRs 15651 and 15654 are a start |
| Weigh a target by what its owner can place before we arrive, and what turning back would cost us | Dan, Dec 27 | **idea**, close to "pick landings by the front expected on arrival" |
| UK reinforces Karelia by transport when a few units tip the defense | Dan, Dec 27 | **idea** |
| Every ship ends its turn with a main fleet or in water the enemy can't attack | Dan's review of game 6, Dec 27 | **built**, branch `proto/main-fleet` af93328d23; level in full games after a fix (7eccc89a80), then part of the fleet stack that loses (see one ocean). A lone British destroyer joins the fleet in 20 of 20 replays of game 6 (0 before). October's fleet grouping cut exposed capital ships from 72 to 55%, but was dropped with its bundle |
| Once the enemy's navy is no threat, stop buying warships and let the fleet split to cover landings; aim for the most economic damage or a kill, not for islands; until then one main fleet | Dan, Dec 27 | **idea**, the phase after `purchaseFleetFirst` (triplea PR 15654), which stops buying when the race is won but doesn't change how the fleet is used |
| At the end of the move, give units with nothing to do a free gain: an empty territory or island on the way, no battle risked, the unit not lost next turn, and still on time for the main goal | Dan, Dec 27 | **idea**, a last step that never overrides an earlier one. October has two relatives in `ideas-october.md`: idle units that make a capture holdable (retakes -25%, games flat) and topping up thin attacks (never built) |
| Fighters on an ally's carrier start from where that carrier moves first: use it, and count it in the enemy's reach | Dan, Dec 27 | **idea**. By reading `ProTerritoryManager`, planes are only counted from where they stand now |
| Keep lone ships with the fleet: the UK destroyer of sea zone 9 joins it in 29 of 40 games and wanders off alone in the others | Dan's review of game 4, Dec 27 | **idea** |
| Give up a front territory that falls anyway: leave an AA gun against blitzing, and no allied fighter | Dan's review of game 4, Dec 27 | **idea** |
| Leave something near France to retake it. Partly an artifact: Germany had no PUs in game 4 | Dan's review of game 4, Dec 27 | **idea**, look again in a corrected game |
| UK measured by the PUs it draws from Germany each turn (target about 30) | Dan, Dec 27 | **idea**, needs a metric |
| Japan's opening: Hard spends round 1 on a factory in 19 of 20 games, Beta in 14 | Dan and game review, Dec 27 | **idea**, cause not studied |
| Work out at the start when each power could kill each opponent, and pick at random among the winning plans | Dan, Oct 26 | **idea**, large; one fixed plan scored -60 in October |
| Count the race between capitals in turns, with the allied help that arrives between two enemy turns | strategy review, Oct 26 | **idea** |
| Take fewer risks when ahead, more when behind | theory | **idea** |
| One plan for the whole alliance: main enemy, where the fleets meet, which coasts need troops; every power works it out the same way | husky81's Commander bot, forum topic 4510, Dec 27 | **dropped** as a fixed plan: Dan, Dec 27: it only encodes Germany first or Japan first and doesn't generalize. The fleets' meeting point waits for the games of the main-fleet rule |
| Finish off an exposed Allied fleet, and count what sinking it is worth to Germany | husky81's game, forum topic 4509, Dec 27 | **idea**. Hard Beta left the Allied fleet alive in Germany's round 1 on WW2v5 1942 TR and was overrun from the sea |

## Measuring

| Idea | From | Status |
|---|---|---|
| Judge a stack of "no worse" changes as a whole, not only layer by layer | runs of Dec 28 | **measured**: the safety rules, landing costs and October's four rules each passed alone or on a base, but together with the main-fleet rule they lose 3.2% TUV ±3.0 and 4.5% production ±4.2 at round 8 against land and sea alone. Split: landing costs with October's rules lose 4.5% production ±4.2; the safety rules are 2.1% TUV ±2.4 down over 240 games. The principles stay (Dan, Dec 28): find the detail that is missing in each |
| Movement points per power and round: available, spent toward an objective, lost; idle units split into "could have moved" and "had nowhere to go", apart from those that hold something | Dan, Dec 28 | **measured**: over four fresh runs idle movement in rounds 1 to 3 says little about round 8 beyond TUV and income (-0.12 ±0.10), so it stays a diagnostic count, not a benchmark number |
| Longer World at War games as a benchmark; only the first round is played today | Dan, Dec 27: rules should hold there first | **idea**. One round takes 5 to 6 minutes a game on a busy box, so longer games fit only a night, or few of them |
| Study how Russia falls on World at War: units spent on trades against units left in Moscow, by round | Dan, Dec 27 | **idea**, needs the row above |
| Threat projection as a benchmark number: how much defense the other side must put up next turn | Dan, Dec 27 | **measured**, `defense_short_land`: the PUs of defenders a side lacks on land. Partial correlation at round 3 with the round 8 gaps, beyond TUV and income, in 324 full games of three Beta runs: -0.32 with TUV and -0.28 with income, noise ±0.11; `exposure_land` -0.18 and -0.22 there, and -0.20 and -0.22 in 549 stored games. Confirmed on a fresh run that had no part in picking it (107 games, ±0.19): -0.25 and -0.21, `exposure_land` -0.08 and -0.07. The lead over `exposure_land` is there at round 3 only, not at rounds 2, 4 and 5. Defense needed in all, reach, pinned units and everything at sea did no better and were dropped. Dan's own formula, territories threatened times firepower times production (`land_threatened`, Dec 28), is as good or better: 831 games of eight runs, round 3, -0.24 with TUV and -0.21 with production ±0.07, against -0.22 and -0.20; it held on the half that had no part in picking it (-0.20 and -0.19), and adds to `defense_short_land`. Not tested: whether an AI that maximizes it wins more. Dec 29, on 456 games of 5 rounds: his formula with production (`reach_fp_prod`) says twice as much about round 5 as the one with TUV in reach (`reach_fp_worth`), -0.25 against -0.12 ±0.09, and is the only one that already says something at round 2 (-0.25 ±0.18 with round 4). Production itself says more than either |
| Choose moves by simulating a turn or two and comparing threat projection, ours against theirs | Dan, Dec 27 | **idea**, once the number is proven. October's rules built directly on pins didn't win games, so measure first |
| Rehearse the enemy's reply: play out each enemy's best answer, every army used once, for a few versions of our turn (as planned, without the weakest attack, no attacks), and keep the best | husky81's Planner and Strategist bots, forum topic 4510, Dec 27; same direction as the row above | **probed**, spike `proto/rehearse` 7c429fe518: works, but dropping attacks changed the choice clearly in 2 of 28 turns, and six repeats of two versions add about 35 s to a turn of about 3 s on WW2v3. Cheap odds are 5 times faster but pick another version in 11 of 28 turns. Versions with one more attack were not tried. Beta judges each territory alone against the strongest attack there, so it fears one army in several places. That fits its reported over-defense of Germany and Italy (topic 4509) **Measured, not built** (117 games, rounds 1 to 6): Beta loses 16.2 income a game to captures that aren't trades, 4.6 of it in empty land, but units standing idle could have held only 0.4. Germany left France empty 62 times and Western Europe 28 times, with an idle unit in reach in 19 of the 86 it could have retaken. So it is a choice of what to hold, not a lack of foresight |
| Play out the enemies' turns once after our plan, find what they would hit, and plug it with units that have nothing better to do, without changing the plan | Dan, Dec 27 | **probing** on finished games: does the prediction match the real attacks, and how many losses were cheap to prevent. Another use of the simulation than the row above |
| Repeat that: block the best thing the enemy does, simulate again, block the next best. Stop when the enemy returns to something already blocked (the last block went a step too far, so take it back), or when blocking costs our own main goal too much | Dan, Dec 27 | **idea**, builds on the row above. One to three infantry in Western Europe are often enough: the enemy must commit so much to take it that it can't do something else. Two ways to judge a block, both behind a flag, each played in the same seats against the same references: the enemy's total gain over its turn drops by more than the block costs, or the enemy returns to an attack already blocked |
| Buy a factory when we would have to change what we buy because we can't place enough units; not whenever PUs outrun the slots | Dan, Dec 27 | **built**, branch `proto/factory-when-bound` 363dd2bb7f, being measured on the land rules with and without it. Oztea's Japan buys Kiangsu in 18 of 30 replays (0 of 5 without), and nobody buys one in the 24 mid-game saves tried. It also ends the UK's India factory in round 1 (5 of 5 before), which Dan calls a good strategic one, so that is open. Had to keep the rich Japan of #15226 (Oztea's Global 1940) buying one, and the UK of WW2v3 1941 not |
| Strategic factories, eg: the UK in India to keep Japan at bay | Dan, Dec 27 | **idea** |
| A second and third reference opponent, each frozen like `Hard 16`: a later Hard Beta, and husky81's bots once a copy exists. Every version plays the same seats against each of them | Dan, Dec 27 | **idea**. `Hard 16` shares its code with everything we test, so it can miss the same things |
| Make the AI's simulations faster, so there is time for more of them | Dan, Dec 27 | **built**, branch `perf/pro-ai`: a turn takes 14 to 35% less processor time (median 24%) with the same decisions; moving it onto main for a PR. 80% of a turn is battle simulation. A longer turn is fine when it plays better |
| When choosing garrisons, count each enemy army once: work out the most the enemy can take in one turn, and defend until that is little, instead of holding every place against the whole army | probe and Dan, Dec 27 | **measured, not built**: over 131 turns ordinary land gets 2.9% of the army's value as garrisons, and dropping them all doesn't strengthen the front (2429 to 2359 TUV). Global 1940 may differ (8.8%, one game) |
| Count each enemy unit once when judging which land can't be held; capitals and factories keep the worst case | the garrison measurement, Dec 27 | **parked**: over 131 replayed turns it writes off less land (44% to 36%) and loses 21 fewer of 879 territories, but Germany loses more factories (11 to 15), because tanks leave a factory that was meant to hold. Retry once the later steps can't do that (`proto/hold-or-leave`). Today each enemy unit counts 2.0 times (2.3 against Russia), and about half of our threatened ordinary land is written off, so units avoid it |
| A battle lost by a wide margin is a blunder unless it was forced (end game, capital falling, cornered): count them in every benchmark, find which step walked in, and fix that | Dan, Dec 27 | **counted in every benchmark** as `lopsided` and `unforced`, see `README.md`; preventing them is **building**. In six Beta runs of 120 games it loses 63 to 71 TUV a game unforced, 2.6 to 2.9 battles, about 70% of it at sea and 81 to 88% when attacked; no run differs from another beyond ±11. What was lost by round 3 says nothing about round 8 beyond the TUV gap (partial correlation +0.03 ±0.08, 653 games). An earlier count, without attacks and rounds 7 and 8: 213 such battles in 120 games, 44 TUV a game, 74% ships, and the AI's own check had flagged 198. Biggest groups: ships left in danger (18 a game), ships moved or placed into it (13), land moved or placed into it (5) |
| **Hold it for real or leave it.** Rank what to defend: a major power's capital and industrial zones first. If not everything can be held, keep the lesser objective out of the enemy's reach (the UK fleet out of range, so that Karelia gets a proper defense) instead of losing it | Dan, Dec 27 | **building**, branch `proto/hold-or-leave`: today a place that still falls counts as defended if it loses no more than without help, and units of a place given up may stay there |
| Battleships and cruisers stay out of a landing when they only add to what the enemy gains by attacking the zone | causes of 199 unforced losses, Dec 27 | **built**, branch `proto/no-walk-into-danger` d1aaedb643: on 46 turns with such a loss, exposed TUV falls from 16.2 to 13.5 with the same income. To be measured in full games |
| Fleets don't accept danger they see: no loss tolerance for the main fleet, count only escorts that really come, and use a doomed fleet before it is trapped | Dan's fleet rules and the same causes, Dec 27 | **worse alone, reworked**, `proto/fleet-risk` bbc3667937: lopsided losses -9.0 TUV a game ±8.5, but -3.2% TUV ±2.8 and -3.9% production ±3.9, because it attacks too little at sea. Cause of a part: small groups were judged like the main fleet. `proto/risk2` b5c36e57f7 judges less than half of the navy like a trade on land (TUV alone, enemy counter-attack at two thirds, which is what it really gains). The main fleet stays strict: there the prediction was right (16.4 predicted, 14.4 real). The rework is still worse on the fleet stack (ea0b586035 against the plane rules: -5.5% TUV gap ±3.0, -6.2% production gap ±4.1): our own army stays level, the enemy's grows, so it kills less. Without calling off sea attacks (906f7df92f) it is level with its base: -0.5% ±3.4, -0.8% ±4.6. So where fleets stop can stay; which sea attacks to call off still lacks its detail |
| **Germany often builds no navy**, since whatever it builds would die. Its starting ships are what it gets and it can't keep them, so draw the most advantage out of them first. Italy losing its navy once the Allies are strong is expected | Dan, Dec 27 | **the buying part holds already**: over 120 games Beta's Germany spends 0 to 8 PUs on ships in 8 rounds, none before round 5. Using the starting ships better is **building**, part of `proto/fleet-safety` |
| Idle units join carriers without planes, and planes without ground units | the same games, Dec 27 | **parked**, branch `proto/no-bare-planes`: acts in one turn of ten, no measurable effect, 200 lines |
| Play against bots that share no code with ours (husky81's Strategist and Commander) | forum topic 4510, Dec 27 | **waiting** for a runnable copy, which Dan asked for in the topic. Hard, Hard Beta and Hard 16 share one program, so games between them can hide weaknesses they all have |
| All land changes that measured no worse, in one build | Dan's bar, Dec 27: no worse is enough, see `CLAUDE.md` | **building**, branch `proto/keep1`: threat value, cheap trades, a fighter and an artillery for trades, border guards, no factory for extra slots, one unit into empty land, planes where they gain most. **Confirmed** by a second run: 240 games against 120 of main give TUV +4.6% ±2.8 and production +6.5% ±3.7 at round 8, growing every round, and no seat clearly worse. London and Berlin positions 28 of 30. Goes to main as one PR |
| Bring back October's neutral ideas that today's code still lacks | Dan, Dec 27 | **built**, branch `proto/october` 3d6bef9b35, not measured yet: small attacks near a threatened capital that it can spare, idle units that make a capture hold, cheaper units in trades, freeing land near an ally's capital. October dropped them only for lacking a clear gain; its losers stay out until we know why they lost |
| Keep a plane with an ally's fleet when it saves the fleet | Dan's review of game 6, Dec 27 | **built**, branch `proto/stay-with-fleet` 99d09ef325, not measured yet: the fighter stays in 20 of 20 replays (0 before). The US fighter left the UK carrier in sz6: Germany's win chance rose from 44% to 84%, the expected loss from 11 to 28 TUV. With the fighter and one destroyer more it is 19% and 0 TUV, and that destroyer was there: it stood in sz8 beside a US transport |
| Leave a lone transport unguarded where the bomber that sinks it is lost next turn | Dan's review of game 6, Dec 27 | **idea** |
| Don't leave one destroyer with a lone transport in a bomber's reach: send it to the fleet, or escort in strength | Dan's review of game 6, Dec 27 | **idea**, goes with the two rows around it; the code today moves ships to defend any own transport it can make hold |
| Choose the fleet's zone by what it threatens and what can hit it, eg sz3 instead of sz6 | Dan's review of game 6, Dec 27 | **idea**, after `proto/living-fleet` |
| Buy no fleet that can't live: with its allies it must hold against the rival's fleet and next build | Dan, Dec 27 | **measured** level in the stack of land and sea rules, branch `proto/living-fleet` 09ae43697d; plays alone later. `purchaseFleetFirst` (triplea PR 15654) keeps buying ships when the PUs run out before the race is won, and checks safety only one turn ahead |
| Count one-sided fleet losses: 30 TUV or more lost at sea for at most a third of that | Dan, Dec 27 | **measured** once, 60 games per side of 8 rounds, without the sea PRs: Beta's UK has 0.62 a game and Hard 16's 0.38, 23 against 14 TUV (37 against 23 cases); the US 0.57 and 0.50. Leaving out round 1, 17 against 4 cases for the UK and 18 against 7 for the US, so Beta does lose fleets more often. Nearly all happen when the fleet is attacked, not when it attacks |
| Pull a chased fleet back toward an ally while buying planes, then strike the pursuer | Dan, Dec 27 | **idea**, extends the navy run of triplea PR 15652 |
| Keep friendly fleets grouped at the moment the big enemy fleet moves, by turn order | Dan, Dec 27 | **idea** |
| Rounds Russia holds Karelia and Caucasus, and German tanks in reach of its factories, as a score | Dan, Dec 27 | **idea**; counted by hand on 40 games: Beta's Russia held Caucasus at round 5 in 9 of 20, Hard's in 16 |
| Save every benchmark game, so a person can open and review it | Dan, Dec 27 | **built**, `saves/` in each run folder (8142f90) |
| Score habits next to strong humans, eg ships outgunned per turn: Japan 4.0 against Dan's 2.2, empty decks 3.8 against 1.5 | October notes | **idea**; scripts exist in scratch |
| Move October's 84 positions with pass rules into `positions/`: 58 opening turns and 26 from Dan's own game | October notes | **idea** |
| Play full games on Big World; October's gains were flat there (-15 ±29) | October notes | **idea** |
| Study and play longer games on World at War, where threats show a turn or two earlier; today it is played for 1 round | Dan, Dec 27 | **idea** |
| Test whether enemy units with a profitable target predict losing; recorded since Nov 1 as `exposure_air` and `exposure_land` | October notes | **measured**: `exposure_land` does, `exposure_air` doesn't; at round 3 `defense_short_land` says more, see threat projection. Dan, Nov 1: a tiebreak, never a driver |
| Land the replay mode that proves a refactoring changed no move (branch `ai-benchmark-replay`) | October notes | **built**, not on main |
| An opponent that threatens and never strikes, to show over-defending | papers | **idea** |
| Count per round which share of the US's new units and fleet goes to Europe and to the Pacific | Dan, Dec 27 | **idea**, next, on the saves of the `sea2` run |

## Rules the AI doesn't know well

Small, and mostly without effect on the maps we measure. From the notes of October and November.

- National objectives about having or not having units somewhere.
- Technology outside the WW2v3 rules; rockets are aimed but never bought; fuel; kamikaze attacks.
- Paratroopers can't open an attack on a defended place or fly in non-combat.
- Separate attack and defense values of planes when buying.
- Triggers don't fire on the copy of the board the AI plans on.
- Blockade value counts all our ships at sea; the last convoy zone of a land isn't worth more.
- Victory cities add to casualty choice even when they don't decide the game.
- The new battle calculator, off by default, leaves out support for AA guns, AA against land units, and
  an ally's improved artillery. Casualty order ignores destroyers' help against submarines (forum p81985).
- A factory that a captor can't use, such as Oslo on Axis Ascension, still counts as a prize.
