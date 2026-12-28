# Pro AI ideas: what October 2026 tried, what shipped, what is still lying around

Written 2026-12-27. "Main" = 1dbcb84288 (Dec 26). "Champion 9" = October's last champion, as code in
`scratch/backfill/t-champ9` (f38bf21a5f; gate source: `scratch/ai-loop/triplea`
`ai-loop-bounded` a81ae2c940).

**How to read it**
- **Old numbers are hints.** October measured win rate against that month's Hard or the previous champion, as
  normalized Elo (nElo ± 95%, ~100-1000 game pairs). "SPRT" = that test. "Kata" = saved positions, with some
  held out from tuning. Today's method is stricter: same seat, fixed opponent Hard 16, TUV and production per round.
- `z` = effect / standard error; October called |z| < 2.5 neutral. Percentile (pctl) 50 = the old AI.
- **Status:** SHIPPED (seen in main's code) · CHANGED (shipped, then altered or weakened) · BUILT (works, never
  shipped: neutral, unmeasured or not accepted) · REJECTED (lost, or was judged harmful) · NEVER BUILT.
- **Only section 1.1 was in champion 9.** Every other idea was not, unless its row says so.
- **Code:** `ai-foo@abc123` = clone `scratch/ai-foo/triplea`, commit abc123.
- "Not in main" was checked by reading the full diffs champion 9 → Oct 31 → Nov 8 → main of the move, purchase,
  value and threat code.

---

# 1. Champion 9 against main: where the gain went

Today's benchmark, % of the board, against Hard 16 (`*` = outside the noise):

| Build | Round 3 TUV | Round 8 TUV | Round 8 production |
|---|---|---|---|
| Champion 9 vs Hard 16 | +1.5 ±1.1* | +3.4 ±3.2* | +6.6 ±4.3* |
| Oct 31 (2bd9057d9c) minus champion | -0.4 ±1.1 | -1.0 ±3.1 | -0.7 ±4.1 |
| Nov 8 (bd229d9bca) minus champion | -1.0 ±1.2 | -4.5 ±3.3* | -5.7 ±4.3* |
| Main minus champion | - | -4.0 ±3.1* | -4.2 ±4.1* |

**The port was faithful.** All 20 champion gates are in the Oct 31 build with the same rules (read in the diff), and it
played level. So the loss is not a forgotten gate: it is something added after Oct 31.

## 1.1 The 20 champion gates

nElo is against the previous champion unless noted. "Hard too" = not limited to Hard Beta.

| # | Idea | By | Gate | October's measurement | Status in main |
|---|---|---|---|---|---|
| 1 | The purchase plan must not count a bombing raid or an air-only win as a captured territory | analysis | PURCHASE_SIM_NO_PHANTOM | +44 ±33 (Revised, vs Hard); failed placements 2.7-10 a turn → 0 | SHIPPED #15122, Hard too |
| 2 | Don't buy units for land taken this turn, where they can't be placed | analysis | PURCHASE_SIM_CONQUERED | +23 ±29; held-out turns that lose units 61/202 → 0 | SHIPPED #15123, Hard too |
| 3 | Score land units bought at the front as defenders: more infantry and tanks, less artillery | analysis of strong humans | BUY_DEFENSIVE_LAND_MIX | with 4 and 5: +70 ±45; Russian artillery in R1-2 3.4 → 1.4 | SHIPPED #15138 |
| 4 | No more warships once own and allied ones match the enemy warships in range | analysis of strong humans | BUY_LESS_IDLE_NAVY | see 3; UK warships in R1-4 1.6 → 0.2. Cost: unescorted UK transports get sunk (trap 18/50 → 0/50) | CHANGED #15139; #15427 lets a first fleet start where only planes threaten |
| 5 | Buy a transport only for units already waiting at the coast | analysis of strong humans | BUY_TRANSPORTS_ON_DEMAND | see 3 | SHIPPED #15140 |
| 6 | "Don't get cooked": if they can take my capital before I can take theirs, buy the cheapest defence there | Dan | DAN_COOKED | +43 ±33, repeat +10 ±20; v3 1941 -22 ±17 | CHANGED #15149: clocks are read on the simulated end-of-turn board (champion: start of turn); #15224 moved it ahead of all other defence buys |
| 7 | The non-combat "defend the capital" stance has to take effect (it was computed, then ignored) | analysis | NCM_DEFENSIVE_STANCE_FIX | +8 ±21; "rarely fires" | CHANGED #15124, Hard too; #15164 makes it fire far more easily (1.3) |
| 8 | Retry a landing dropped for an attack that was itself dropped later | analysis | AMPHIB_READD_DROPPED | with 9: +4.5 ±18.7 | SHIPPED #15125, Hard too |
| 9 | Win a sea battle and land behind it in the same turn, **Axis only** | forum / analysis | AMPHIB_CAN_OPENER@Axis | kata 0/6 → 4/6; for the Allies it cost 9.8 TUV per firing position | CHANGED #15134, then #15165 opened it to all players |
| 10 | …only for a capital, a factory or land that can be held | analysis | AMPHIB_CAN_OPENER_VALUABLE@Axis | see 9 | CHANGED #15186: a capital or factory that can't be held must also gain TUV |
| 11 | Place bid units where they win round-1 battles | forum | BID_PLACE_FOR_R1 | +31 ±24; +0.49 TUV per bid PU (was +0.03, humans +0.47) | SHIPPED #15136 |
| 12 | Count free carrier deck when buying fighters | analysis | PURCHASE_CARRIER_DECK_FIX | +26 ±29 | SHIPPED #15126, Hard too |
| 13 | Park a warship where it blocks an enemy landing | forum | SEA_BLOCKER | 13-16 together: LHTR +19 ±27, v3 -8 ±20; fires 0.2 times a game | SHIPPED #15133, #15392 |
| 14 | A bomber that an attack doesn't need raids a factory without AA | forum | SBR_WHEN_FREE | see 13; kata 0 → 20/20, almost never arises | SHIPPED #15132 |
| 15 | Fight a round or two and retreat when the land can't be held | forum | STRAFE_CANT_HOLD | see 13; kata 0/20 → 7-9/10 | SHIPPED #15135, #15464 |
| 16 | Leave factory slots for units still held from earlier turns | analysis | PURCHASE_HELD_UNITS | see 13; 45/450 → 0/180 | SHIPPED #15130 |
| 17 | National objectives count in the value of a territory | Dan | NO_VALUE | v3 +34 ±27; Allied income z +3.7 to +5.1 | SHIPPED #15137, #15395 |
| 18 | Lose a plane rather than the last land unit, so the territory is taken | Dan (Berlin won, not captured: ~130 PU) | CAPTURE_KEEP_LAND | alone -28 ±21, so 19 was added | SHIPPED #15128, Hard too |
| 19 | …but only when the capture is worth more than the plane | Dan | CAPTURE_KEEP_LAND_WORTH | 18+19: -0.6 ±15 | SHIPPED #15128, #15142, #15143, #15150 |
| 20 | Sea zone values summed the wrong thing | analysis | SEA_VALUE_FIX | -4 ±15 | SHIPPED #15127, Hard too |

## 1.2 What champion 9 does that main no longer does

These are behaviours, not missing gates. All were read in both code bases.

| # | Champion 9 | Main | Changed by |
|---|---|---|---|
| 1 | Takes an attack if it **wins** ≥65% and the average survivors include a land unit | Must **capture** in ≥65% of the simulations. That refuses light trades, see the box | #15159 |
| 2 | Spare planes go to the attack with the lowest odds, so many small trades get one plane | They go to the most valuable attack that isn't safe yet | #15159 |
| 3 | The capital is checked against the strongest single enemy army | …and against all enemy armies in turn: in combat move, non-combat and purchase; the purchase covers every factory | #15214, #15393 |
| 4 | Units next to the capital count for its "local superiority" | Only units in the capital count, so it reads threatened more often | #15164, Hard too |
| 5 | The Allies never land behind a sea battle | They do | #15165 |
| 6 | Territory value has no victory-city term | +5 PUs per victory city. **On in all three benchmark maps** (LHTR: Honorable Surrender; v3: Projection of Power) | #15173 |
| 7 | A new factory only at 3+ production (or with PUs left at the end), with enemies near | Also at 2 production, anywhere with local superiority, when PUs outrun the slots | #15226, #15228 |
| 8 | Leftover PUs prefer planes 10 to 1; at most a third of the slots are upgraded, far territories first | Leftover slots get hit points (infantry), then upgrades by firepower per PU, all slots, front first | #15227, then #15228 |
| 9 | Banks PUs for a fleet | Never banks | #15224 |
| 10 | Buys bombers with leftovers | Leftover air is fighters only | #15224 |
| 11 | General defenders first, then the cooked capital | Cooked capital first | #15224, #15394 |

Rows 1-7 are from the lost week, rows 8-11 are later (the cap in row 8 is from the week).

> **Row 1 is the one to test first.** Dice odds, computed here with a small exact calculation, infantry lost first as the
> calculator does:
>
> | Attack | Wins | Captures | Main (65% floor) |
> |---|---|---|---|
> | 1 inf + 1 fighter vs 1 inf | 90% | 54% | refused |
> | 1 inf + 2 fighters vs 1 inf | 100% | 61% | refused |
> | 2 inf + 1 fighter vs 2 inf | 81% | 59% | refused |
> | 2 inf + 1 fighter vs 1 inf | 99% | 93% | taken |
>
> That is Dan's own cheap trade: "If I can send 1 inf and air every turn to your 1 inf and 1 arty, I'm netting +4 PU on
> you." Main must send a second land unit or skip it. #15159 was checked on a single Russian round-1 position. Its
> October cousin (CAPTURE_NEEDS_LAND + ATTACK_DROP_LOWER) was REJECTED at -46 ±48.

## 1.3 The lost week: every AI commit in 2bd9057d9c..bd229d9bca

**The last two columns are guesses** from reading the diffs. "Beta" = Hard Beta only. Hard has not lost against
Hard 16 (round 8 +1.3 ±3.2 / +3.5 ±4.4), which points at Beta-only commits first.

| Commit | PR | What it does | Beta | Suspect (guess) | Why (guess) |
|---|---|---|---|---|---|
| fdbe724870 | #15159 | Capture odds instead of win odds; planes to the best attacks | yes | **high** | Refuses light trades every turn on every front; income erodes slowly |
| 37ef4dab97 | #15214 | Defend the capital, and factories in purchase, against enemy armies in turn | yes | **high** | Bites when two enemies reach one capital (Moscow, about R4+). In combat move it cancels attacks one by one even when the capital falls anyway; its non-combat half has a guard against that. Its own test read worse (TUV lost ~217 vs ~131) and shelving was advised |
| f1f4451577 | #15164 | Landings through canals an ally opens; only units in the capital count for superiority | no | **high** | The second part triggers the stance of 1.1 row 7 and rejects forward defences 2-3 steps from the capital. Hits Hard as well, so it can't explain the Beta-Hard gap alone |
| cc607237ab | #15226 | Factory when PUs outrun slots | yes | medium | 15 PUs for a 2-production site; competes with transports and fleet |
| 03175edd1f | #15173 | Victory cities in territory value | yes | medium | On in all three maps; pulls units toward cities, untuned |
| a61297e1d0 | #15165 | Allies may land behind sea battles | yes | medium | October measured the cost; accepted as a trade-off to "improve later" |
| 524798358a | #15186 | Landings on capitals/factories need a hold or TUV gain | yes | low-med | Trims the Axis capital grab champion 9 had |
| 85f4913a38 | #15227 | Leftover air stops at half the force's value | yes | low-med | Fewer planes for island powers |
| db20eed26a | #15191 | Stranded air lands where it is safest | no | low | Only when the engine asks |
| d5af5edf06 | #15172 | Stranded air lands at the most ground strength | no | low | Replaced by #15191 |
| d9713b268a | #15160 | Subs join allied fleets; no sea defenders against planes alone | yes | low | The second part leaves new ships in factory zones less guarded |
| bc69ca8a65 | #15189 | Bomber, bombard and rocket targets by value | yes | low | Should help |
| f5d7f540d5 | #15178 | Damaged ships go to repair | yes | low | v3 only |
| bd229d9bca | #15212 | Hold a retaken capital | yes | low | Rare; no gain in its own test (garrison 4.5 → 9.6, still retaken 10/10) |
| 22858f2f62 | #15179 | Drop landings that enemy subs would block | no | low | Only where that rule is on |
| 858767d7ea | #15163 | Scrambling against landings | yes | none | No scrambling on the benchmark maps |
| dd7b2b0bae | #15216 | Blockade zones have value | yes | none | No blockade zones there |
| 9a439c6203 | #15185 | Launch interceptors | yes | none | No air battles there |
| d5b52b3061 | #15169 | Air battles in the odds | no | none | Same |
| e471e23bd7 | #15168 | Airlift paratroopers | no | none | Needs the tech |
| 4dee7e29da | #15190 | Paratroop drops | no | none | Needs the tech |
| 2068c36d8d | #15167 | Rocket targets | no | none | Needs the tech |
| 33655af1e8 | #15166 | Strength estimate for tech | no | none | Tech only |
| a5e9af6311 | #15170 | Income from units | no | none | No such units there |
| 11a37958d0 | #15184 | Territory effects, required units, disabled units | no | none | Map rules not used there |
| 9332c82b55 | #15183 | Keep moves and politics legal | no | low | Changes how moves are merged and capped |
| f497998238 | #15182 | No illegal moves out of contested land | no | low | Contested land is rare on these maps |
| 2eb871d772 | #15181 | No illegal non-combat unloads | no | none | Removes refused moves |
| a191dafb78 | #15180 | No illegal non-combat loads | no | none | Removes refused moves |
| ad5c788ac9 | #15188 | Zero-cost units | no | none | Guard |
| 14aaf5423b | #15161 | Optional bounded battle calculator | no | none | Off by default |
| 0408bdc8a2 | #15225 | Replayable randomness | no | none | Meant as no change |
| 912b77a36f | #15217 | Scoring formulas moved to ProScoring | no | none | Formulas read the same |
| 914dda839b | #15220 | UI scale | no | none | Not AI play |
| b18832e136 | #15213 | Test | no | none | - |

- **Cheapest way to split it:** the Nov 3 build (9a439c6203) was queued on 2026-12-27. Bad already → #15159, #15164,
  #15173 or #15165. Still level → #15214 or #15226.
- **Then test one at a time on main,** not on old builds: put champion 9's rule back behind a switch, #15159 first.

**Caveats.** Champion 9 also ran on October's engine. Its October numbers used the bounded calculator, whereas today's
benchmark ran it on the default one. Single-commit effects may be too small to see at 21 games a seat.

---

# 2. The current themes

## 2.1 Threat projection: kills that save defenders

**Dan's principles**
- "A really threatening strike forces the defender to give up all positional advantage."
- "To shorten that time line, you need mobile units. Mobile units are less able to be pinned."
- "So, if I lose a tank at 5 TUV for your one infantry at 3 TUV, I'm effectively producing -2 TUV in income per turn."
- Units that travelled long are "a high time investment; killing them with fresh, factory-adjacent units is a good
  trade." (condensed)
- Effective combat power is about 1 / turns to reach the target. (condensed)
- The question behind it all: "are you making it purchase something else?" (condensed)
- December (paraphrased): value a kill by the defenders it saves next turn, less where we can counterattack. Tanks and
  fighters count far more than infantry. Units far from home count more.

**Facts**
- A tank ties up everything within 2 steps, a fighter within 4: a German tank in East Poland reaches 6 Russian
  territories, infantry 2.
- Main's attack score is TUV swing + production − 2/3 of the counter-attack. It has no term for threat, reach or
  distance from home.
- Plain TUV was the best single predictor of the winner (AUC 0.73).

| # | Idea | By | Gate | Measured | Status | Code |
|---|---|---|---|---|---|---|
| 1 | Add to an attack's score the defenders its kills free next turn, by the reach of the killed units | Dan | - | - | NEVER BUILT in October; being prototyped now in `scratch/threat` | - |
| 2 | Killed units count more the farther they are from their factories (travel time already paid) | Dan | - | - | NEVER BUILT | - |
| 3 | Bonus for killing types the owner stopped buying | Dan | REPLACEMENT_KILL | held out +2.0 TUV of such units killed; v3 -18 ±36 | REJECTED, but its bonus knew nothing of reach or saved defenders | `ai-loop-replkill@fd46672976` |
| 4 | Pins: units that threaten a capital or victory city hold its defenders there; don't move a pinning stack away | Dan | DAN_PINS | screen +103, SPRT +2 ±28 | BUILT, neutral | `ai-model-dan@4993583f45`, also in t-champ9, off |
| 5 | The same as a small bonus on staging territories | Dan | DAN_SOFT_PIN(_GRADED) | neutral, z ≤ 1.6 | BUILT | `ai-model-dan-soft@f673b1c7c5` |
| 6 | Threaten the capital, then take what its defenders left open | Dan | CAPTHREAT_NCM / _EXPLOIT / _PINNED | tuning: Russian income -1.2 (z -2.6); held out flat | BUILT | `ai-loop-capthreat@9583b58f02` |
| 7 | Every move is judged by what the opponent buys next: did I make it react? | Dan | OPP_PURCHASE_LOG | log only: where it places is predictable, what it buys hardly | BUILT (predictor), NEVER BUILT (use) | `ai-opp-purchase@348919e482` |
| 8 | Tiebreak: don't leave units where the enemy has a profitable strike (one unit to France, not infantry and artillery, when one does) | Dan | - | a benchmark metric only | NEVER BUILT | metric: triplea efcecf55b3 |
| 9 | Predict the pullback: when my clock on a capital shortens, plan to take what its neighbours give up | Dan | - | the pullback is visible in data (home share of land TUV 0.84 → 0.99); the ally's gain wasn't | NEVER BUILT | - |

## 2.2 Russia's opening

**Facts**
- Strong humans go all in on West Russia and Ukraine and skip Belorussia. Hard sent 8 of 20 units at West Russia and
  split three ways.
- West Russia is German at the end of round 3 in 78% of the AI's games, 15% of the humans'.
- In 40 current games on v3 1941, Hard Beta's Russia killed 2.1 German tanks in R2-3 where Hard's killed 3.6, and had
  lost the Caucasus by R6 in 12 of 20 (Hard 2 of 20).

| # | Idea | By | Gate | Measured | Status | Code |
|---|---|---|---|---|---|---|
| 1 | R1: buy 3 tanks + 3 infantry, hit West Russia and Ukraine with everything | human standard | scripted opener e1 | **+25 ±13 TUV at round 4**; Ukraine won 100/100 (Hard: wins 73% of its tries); Allied income pctl 74/69/61 in R2-4; win rate 7% vs 5% | BUILT as a script, no AI rule | `ai-openers@28d7c51b72` |
| 2 | Concentrate: fewer R1 targets, each with everything | analysis | - | follows from 1 | NEVER BUILT as a rule; #15159 does it for planes only | - |
| 3 | Keep the front stack together, charge trades the full counter-attack, hold a bastion | analysis | CM_KEEP_FRONT_STACK, CM_TRADE_FULL_COUNTER, NCM_FRONT_BASTION | held out R2 TUV -15 → -9 / -12; in games 2-15 as the Allies, and -109 ±88 | REJECTED | `ai-loop-russia@2249d62aaa` (A), `@6aaf2aa379` (B) |
| 4 | Take attacks above 50% capture odds with a TUV gain on a front where we are the attacker | Dan | - | - | NEVER BUILT; needs the front reading of 2.5 row 4 | - |

## 2.3 Unit mix: artillery, tanks, a support fighter

**Dan's principles**
- "The faster, the more tanks they buy. The slower, the more artillery+infantry they buy… The timing dictates when you
  stop buying the slow units."
- "Bombers are the extreme example."
- His measure is cost per attack + hit point: inf+art 1.17, tank 1.25, infantry 1.5, fighter 2.5, bomber 3.0. For
  defence, infantry is best at 1.0.
- Planes make trades cheaper: "you send less ground". (condensed)
- December (paraphrased): Russia wants mostly infantry with some artillery and tanks, and a fighter. Hard over-buys
  artillery, so don't copy it.

**Facts** (strong humans vs the AI)
- Russian artillery in R1-2: 0.8 vs 3.2 for old Hard. Current Beta overshot the other way: 1.8 in R1-3 vs Hard's 5.7.
- Tanks per turn in R3-6: Russia 1.4-1.9 vs 0.6-0.8.
- Germany R1: 9.2 infantry + 1.2 tanks vs 5.3 + 4.3.
- 47% of the AI's slow German units are bought too late to reach Moscow before it falls (humans 23%).
- Main's upgrade step ignores artillery support: it ranks tank 1.5, artillery 1.0, fighter 0.57.
- Current Beta's Germany buys no planes at all on Big World (humans 10-15% of spend).

| # | Idea | By | Gate | Measured | Status | Code |
|---|---|---|---|---|---|---|
| 1 | Pick the strike round, then stop buying what can't arrive by then | Dan | STRIKE_TIMED_PURCHASE | -13 ±19 TUV after 3 rounds; it only ever added late tanks | REJECTED as built; the infantry-first half was never covered | `ai-strategy@d077411da8` |
| 2 | Choose a plan in R1 (say Moscow in R6) and buy for it | Dan | DAN_PLAN | -60 | REJECTED | `ai-model-dan@4993583f45` |
| 3 | At least a human share of infantry for Germany | analysis | BUY_FODDER_FLOOR@Germans | z -1.6 | BUILT, neutral: human buys don't help while the AI's moves can't use them | `ai-purchase-gaps@0fcccd60bf` |
| 4 | At most a human share of infantry for Russia, so more tanks | analysis | BUY_FODDER_CAP@Russians | z +0.1, held out -11 | BUILT, neutral | same |
| 5 | Pad a stack that enemy planes can strafe with cheap hit points | Dan | part of DAN_PINS | see 2.1 row 4 | BUILT | t-champ9, off |
| 6 | Count artillery support when upgrading leftovers | analysis | - | - | NEVER BUILT | - |
| 7 | A fighter for each land power, as support for trades | Dan | - | variant `coast-planes` (Dec): German planes 0 → 2-8% of spend; side effect UK/US plane share doubles | BUILT in December, not shipped; its strength alone is unmeasured | triplea branch `triplea-ai-coast-planes` 1376707c8a |
| 8 | Leftover PUs: hit points first, then firepower | Dan / analysis | - | no clear effect | SHIPPED #15228. Suspected of leaving Japan no PUs for ships | main |
| 9 | Value units that weaken the enemy (anti-tank and the like) | forum | - | - | SHIPPED #15242 | main |

## 2.4 Light or heavy captures, and trading territories

**Dan's principles**
- "If I outproduce you, and we trade 1:1, I'll eventually have a lot more than you."
- "If I can send 1 inf and air every turn to your 1 inf and 1 arty, I'm netting +4 PU on you."
- The UK rightly lands in France, but "committing artillery too gives more TUV to a German counter that uses air".
  (condensed)
- "It's 87 PU gained at a cost of 12." (Berlin, on when to spend a plane to keep the land unit)

**Facts**
- 71% of captures judged unholdable are retaken within the round.
- Strong human Allies make **more** cheap safe attacks than the AI, not fewer: ratio 0.91 vs 0.69 a turn; UK 3.4 vs
  2.1 attacks a turn.
- Net per German trade: Dan +4.7 TUV, champion 8 +2.7.

| # | Idea | By | Gate | Measured | Status | Code |
|---|---|---|---|---|---|---|
| 1 | Swap units between attacks so that a trade is done by the lightest ones, planes included | analysis, Dan's France case | TRADE_REASSIGN | light France landing held out **0/30 → 20/30**; trades get cheaper; games flat, LHTR Axis z -2.4 | BUILT, paused before its SPRT | `ai-loop-trade2@f9edcf6c1b` |
| 2 | Keep the small trades near Moscow that the defensive stance drops, as long as the capital holds at 95% | Dan / analysis | CAPITAL_ENOUGH_TRADE@Russians | **held out: Russian income +0.69 (z 2.4), territories +0.49 (z 2.9), German TUV -10.9 (z -3.9), capital as safe; LHTR +11 ±23, v3 +17 ±26** | BUILT: accepted as the champion 10 candidate, never shipped | `ai-loop-capenough@841e509cde` |
| 3 | Win each trade with the cheapest units that do it | analysis | TRADE_LEAN | neutral | BUILT | `ai-loop-trade@57970b676b` |
| 4 | …and skip the trades that lose value | analysis | TRADE_LEAN_DROP | TUV -3.7 ±2.3 | REJECTED | same |
| 5 | No tanks in trades on cheap land | forum / analysis | TRADE_CHEAP_LAND | +13 ±88 | BUILT, neutral | `ai-critiques-triage@1522a26547` |
| 6 | Take tanks out of Russia's trades (26 tanks lost in Dan's game, 24 of them in trades) | Dan / analysis | TRADE_SPARE_TANKS(_DROP)@Russians | 1-2 fewer tanks lost a turn, but Allies z -2.5: fewer trades, less income | REJECTED. Lesson: replace the tank, don't drop the trade | `ai-loop-rutanks@a7e5b0d02d` |
| 7 | Judge "can I hold it" by the units actually sent, not by all that could go | analysis | CAN_HOLD_ASSIGNED | TUV -2.8 ±2.4. The flaw is real: 29% of "holdable" captures are retaken, 26 TUV a game | BUILT, no game test; main still counts all units | `ai-patch-canhold-assigned@78774ac3f6` |
| 8 | Add the cheapest idle units that make a capture holdable | analysis | CAN_HOLD_COMMIT | retakes -25%, TUV flat | BUILT, no game test | same clone, `@dddbe512be` |
| 9 | A capture counts only with a land unit left; drop the weaker attack to save a stronger one | analysis | CAPTURE_NEEDS_LAND + ATTACK_DROP_LOWER | Ukraine 52 → 70% in katas, **-46 ±48 in games** | REJECTED in October, yet #15159 later shipped a close relative | `ai-patch-retreat@58374f2144` |
| 10 | Stricter odds for "can hold" | analysis | CAN_HOLD_STRICT, CAN_HOLD_TRADE | 0 ±22, changes 0.9% of checks | REJECTED (no effect) | t-champ9, off |
| 11 | Top up thin attacks to about 98% with idle units | forum | - | - | NEVER BUILT | - |

## 2.5 Turtling and fronts

**Dan's principles**
- "If the other side can kill strike before you, it does mean you are cooked."
- "Having to 'turtle' is devasating [sic] because all positional advantage is given up to defend the capital."
- "Buying infantry to hold land = the lose-slowest mode." (December, as noted)
- Defend where you can't push, to push where you can win. (condensed)
- Garrison: enough that the enemy has under 10% on the capital. "Every unit that doesn't move is a lost resource."
  (condensed)
- December (paraphrased): a Russia that turtles in round 4 instead of 7 loses the game; the Allies need 4-5 rounds.

**Facts**
- The AI's Russia keeps 2.4 times the defenders Moscow needs (median).
- Turtling at a 2-round clock costs Russia about 6 PUs of income over 2 rounds.
- 41 of 62 capital falls were already lost on the owner's last turn, so late rescue rules can't help.
- When the clock reads 2, Moscow falls within 2 rounds in 73% of the AI's games, 19% of the humans'.
- Trades are even on every front. Production is what diverges: Russia 17 vs 26, Germany 47 vs 36 in R7-8.

| # | Idea | By | Gate | Measured | Status | Code |
|---|---|---|---|---|---|---|
| 1 | Send home defenders beyond what the capital needs to the front | Dan | CAPITAL_ENOUGH (+_FRONT, _NEAR, _10) | four variants neutral or negative | REJECTED; the trade version (2.4 row 2) worked | `ai-loop-capenough@b0b64c79dc` |
| 2 | Defend against all enemy powers together | analysis | CAPITAL_COMBINED_THREAT, then _SERIOUS | Moscow held 5/108 → 36/108 in katas; in games -12 ±33 | REJECTED in October; #15214 shipped the same idea | `ai-patch-capital@ea36c2692e` |
| 3 | Look two turns ahead on the capital | analysis | CAPITAL_LOOKAHEAD_THREAT | held 32/72 vs 11/72, but turtles early | REJECTED | `ai-patch-capital@5b2eb40779` |
| 4 | Where we outproduce the enemy on a front, accept even trades | Dan | DAN_FRONTS | +21, wide error | BUILT | `ai-model-dan@4993583f45`, t-champ9, off |
| 5 | …as a small bonus | Dan | DAN_SOFT_FRONT, _CLOCK, _X2 | neutral | BUILT | `ai-model-dan-soft@f673b1c7c5` |
| 6 | Only capitals and victory cities are goals; other land counts if its income arrives before the decision | Dan | DAN_OBJECTIVES | 0 alone, but the only one of the seven whose removal hurt | BUILT | as row 4 |
| 7 | Value land by how many turns both sides' supply can hold it | Dan | DAN_SUPPLY, DAN_SOFT_SUPPLY | +12; soft +4 ±20 (590 pairs) | REJECTED | as rows 4 and 5 |
| 8 | A factory where it adds the most force at the target: "This is actually the reason to make factories!" | Dan | DAN_FACTORY | -75 | REJECTED | as row 4 |
| 9 | All seven of Dan's rules together | Dan | AI-1 | -38 ±88, 7-23 as the Allies | REJECTED: "sound as measurement, harmful as decision rules" | as row 4 |
| 10 | Buy the maximum defence when the enemy clock is ≤ 3 | Dan / analysis | CAPITAL_CLOCK_RESERVE | no change | REJECTED | `ai-strategy@d077411da8` |
| 11 | Count shipped troops in the clock | analysis | DAN_COOKED_AMPHIB | fires on 1.6% of turns, neutral | BUILT | `ai-cooked-amphib@f953b034bd` |
| 12 | Drop attacks that expose the capital; garrison it; fly planes home | analysis | CM_CAPITAL_GUARD, CAPITAL_GARRISON, CAPITAL_FLY_DEFENCE + _MOVE_SAFETY | held out -0.03 / -0.02 | REJECTED | `ai-loop-capital@e4c41ef77f` |
| 13 | Hold a share of Russia's units back as a reserve | analysis | NCM_CAPITAL_RESERVE | no gain | REJECTED | `scratch/ai-patch-russia` |
| 14 | Read each side's flows and put the spare TUV where it tips a front | Dan | FLOW_ALLOCATOR, FLOW_MOVE, FLOW_ONE_PUSH | tuning +1.6 income, held out -3.3 (z -1.5) | BUILT, paused. Placement was already as concentrated as Dan's; the gap is movement | `ai-loop-flow@ed25ba0300` |
| 15 | Capital can't be held: buy fighters that can leave | Dan | - | Russia bought only fighters; -11 to -5 losses of 17 when removed | REJECTED: shipped #15224, removed by #15343 | - |
| 16 | Fly planes out of a territory that will fall | Dan | - | - | NEVER BUILT | - |
| 17 | A garrison check at the end of the move | analysis | - | offline: would stop too few falls per false alarm | REJECTED offline | `scratch/ai-garrison-check` |
| 18 | Defend coastal land against landings (the Paris case) | analysis | NCM_DEFEND_AMPHIB_TARGETS | France lost 24/24 → 18/24 in one set, walk-in still 10/10 in another | BUILT, dropped; main still never garrisons such land | `ai-blunders@60d90b3513` |

## 2.6 The UK as harasser, and Allied support for Russia

**Dan's principles**
- Relief for Russia counts as profit; the UK should draw off about 30 PUs a turn from Germany. (December, paraphrased)
- "An unused transport is generally a blunder."
- "Each territory in the pipeline should then have 5 transports so now you can use the transport chain to deliver 10
  infantry per turn."
- A factory the UK can hold in France is a huge threat: about 4 units a turn that Germany must match. (condensed)

**Facts**
- Strong humans land 6.6-7.7 UK units in the USSR; the AI 1.0-1.8. UK and US TUV there in R6: 65 vs 24.
- UK landings in R2-6: 38 units vs 24. 75% of US landings go to rear areas.
- The UK leaves Moscow the turn before a Japanese capture in 47 of 66 cases.
- The UK's R1 landing in Western Europe pays: cancelling it lost games.

| # | Idea | By | Gate | Measured | Status | Code |
|---|---|---|---|---|---|---|
| 1 | UK/US units reinforce the Soviet front and liberate Soviet land | analysis | ALLY_FRONT_REINFORCE / _UNLOAD / _LIBERATE | units do move; Moscow held to R8 42% vs 40%, gap -42 vs -53 (< 1 SE) | BUILT | `ai-patch-allyhelp@0153c54f95` |
| 2 | …and Moscow itself | analysis | ALLY_CAPITAL_REINFORCE(_COMBINED), ALLY_CAPITAL_HOLD | same / no effect | BUILT | same; `ai-loop-capital` |
| 3 | Keep the UK pipeline full: cargo to the coast, ship it | Dan | PIPELINE_CARGO/SHIP@British | landings +0.8 tuned, -0.7 held out. In Dan's game the cause was no cargo, in self-play cargo that never loads | BUILT | `ai-loop-ukpipe@e2fd5d1c89` |
| 4 | Empty transports return to waiting cargo | Dan | TRANSPORT_SHUTTLE_RETURN | UK idle 38 → 34%, neutral | BUILT | `ai-loop-shuttle@2b6f98f5a7` |
| 5 | Don't shuffle transports between rear areas | analysis | TRANSPORT_NO_REAR_SHUFFLE | **as Allies +0.09 ±0.06 score, as Axis -0.12 ±0.06** | BUILT; the Allies-only version was never tested | `ai-patch-naval@bb36e311fc` |
| 6 | Land by the value of the front, stage toward it, don't dump cargo | analysis | AMPHIB_STAGING_VALUE / _FRONT, SEA_UNLOAD_BY_VALUE / _NO_DUMP | v1 4-25 as the Allies; v2 -5 ±88 | REJECTED (v1), BUILT (v2) | `ai-patch-allied-landing@5ac120c962` |
| 7 | Don't leave transports exposed after landing | analysis | TR_ASSAULT_EXPOSED, TR_UNLOAD_SAFE_ZONE | the first cancels the good UK landing; the second -14 ±20 | REJECTED | same |
| 8 | Cap transports by what the coast can load | Dan | TRANSPORT_BUY_CAP | no effect; the tight version hurt the Allies | REJECTED | `ai-loop-transport-buy@16f8dda516` |
| 9 | Chain of transports that collapses into one strike | Dan | - | - | NEVER BUILT | - |
| 10 | Escorts where own transports are | analysis | BUY_LESS_IDLE_NAVY_ESCORT | traps fixed, -28 ±39 | REJECTED | same clone as 8 |
| 11 | UK spends its last PUs; the US buys a fleet carrier and keeps planes in reserve | analysis | BUY_SPEND_REMAINDER, BUY_FLEET_CARRIER, BUY_AIR_RESERVE | z +0.3 / +0.8 / +0.1 | BUILT, neutral | `ai-allied-purchase@464e60bba6` |
| 12 | Human UK round 1: hit Japan's ships, retake Egypt, skip France | human standard | scripted opener e3 | **-15 ±12** | REJECTED | `ai-openers@28d7c51b72` |
| 13 | Score an attack by the PUs it makes the enemy divert | Dan | - | - | NEVER BUILT | - |
| 14 | Defend a remote factory with planes (India) | Dan's game | FACTORY_AIR_RESERVE@Allies | Bombay 0/20 → 14/20; -8 ±20 | BUILT, not accepted | gate commits 98c7c4f6d2, b93017224f; `scratch/ai-loop-factorydef` |
| 15 | Transports that start a turn loaded may land (bug since 2022) | analysis | - | sea attacks 52 → 94 units a game; no gain seen vs Hard | SHIPPED Dec 27, #15634 | PR |
| 16 | The UK counts a neutral as an enemy it can walk to, so it never puts its fleet first | analysis | - | - | SHIPPED Dec 27, #15642 | PR |

## 2.7 Japan's round 1

**Dan's principles** (review of champion 8, condensed)
- "Japan did not strike the US fleet round 1; blunder." Use all fighters but one, the bomber, and a sub or destroyer
  that reaches. Keep about 4 fighters alive. Don't strike with surface ships.
- "Navies should be grouped." Ships outside the group should be unattackable or on their way to it.
- "Naval battles are decisive… the transport chain then starts."
- Japan's home needs no ground troops: "10 units that won't move = wasted movement".

**Facts**
- Strong humans buy 2+ transports in R1 in 93% of games and a factory in 11%; the old AI 0% and 91%.
- They land 30 units in R2-4, the AI 16.
- Champion 8 struck the US fleet in 0% of the test positions.

| # | Idea | By | Gate | Measured | Status | Code |
|---|---|---|---|---|---|---|
| 1 | Strike the enemy fleet when it pays, planes first | Dan | STRIKE_FLEET | with 2: **strikes 4/0% → 49/38% (tuned/held out), US ships sunk 0 → 26 TUV held out**. Whole bundle: v3 Axis at round 10 z +3.9, LHTR -2.8 | BUILT; **never tested without the rest of the bundle** | `ai-loop-navy@4a8dfa7faa` |
| 2 | Count carriers that will move up as landing spots for the strike | Dan | STRIKE_CARRIER_LANDING | see 1 | BUILT | same |
| 3 | Keep the fleet together; planes cover it; retreat when outgunned | Dan | NAVY_GROUP, NAVY_AIR_COVER, NAVY_RETREAT, NAVY_SEA_COUNTER | exposed capital ships 72 → 55%. Without NAVY_GROUP: LHTR **-45 ±29** | REJECTED | same |
| 4 | Transports before a factory | analysis | BUY_SHIPPING_BEFORE_FACTORY@Japanese | z -1.5 | BUILT, neutral | `ai-purchase-gaps@0fcccd60bf` |
| 5 | Don't hoard for a fleet | forum / analysis | SAVE_UP_CAP | v3 +32 ±88 | SHIPPED in another form (#15224: never bank) | main; gate in `ai-katafix-accept@5df23f2ac6` |
| 6 | Garrison Japan only to need | Dan | see 2.5 row 1 | kata: 5-23% of positions pass | NEVER BUILT for Japan; `lift-first` (Dec) shrinks the pile 28 → 19 | triplea branch `triplea-ai-lift-first` 9a83ff1f66 |
| 7 | Buy the fleet before land units | Dan | fleet-first (Dec) | Japan's warships 5 → 17-35% of spend. All December variants together -56 to -84 vs Hard, main -61 | BUILT in December, no strength gain | triplea branch `triplea-ai-fleet-first` 5cc0c41df7 |
| 8 | "Overwhelm one front": place factories and land units for one direction | Dan | - | - | NEVER BUILT | - |
| 9 | Hedge the first buy (air, carrier, a transport or two) until the US shows its direction | Dan | - | - | NEVER BUILT | - |

---

# 3. Everything else

## 3.1 The US and the Pacific

Dan: "The US should constantly threaten Japan's income and capital more than its units." Island grabs only to deny a
landing or staging spot, "otherwise only when there's nothing better to do". (both condensed)

| # | Idea | By | Gate | Measured | Status | Code |
|---|---|---|---|---|---|---|
| 1 | Grab islands with an escort | Dan | ISLAND_GRAB +_ESCORT +_FOCUS | -13 ±20; tuned 30/50, held out 2/30 | REJECTED | `ai-loop-uspacific@43834b9ce8` |
| 2 | …only to deny landing spots | Dan | ISLAND_GRAB_DENY | no gain | REJECTED | `ai-loop-uspacific@d18d2deedd` |
| 3 | Keep the US fleet out of losing battles | Dan's game | FLEET_SAFE@Americans | -10 ±20 | REJECTED | as 1 |
| 4 | Buy a fleet for one theatre, threaten Japan, then swing south | Dan | FLEET_PLAN_BUY / SWING / DECISIVE | Japan's income -4.4 tuned (z -3.0), -1.8 held out; -13 ±22 | REJECTED: most of Japan's growth is in Asia | `ai-loop-uspacific3@ebe4ad2206`, `ai-loop-uspacific4@f13c57e1ba` |
| 5 | Weigh what a landing's retake costs; cap the odds for fleet defence | analysis | LANDING_COUNTS_RETAKE, FLEET_DEFEND_WIN_CAP | mixed | BUILT | `ai-patch-naval@bb36e311fc` |

## 3.2 Whole-game models

| # | Idea | By | Gate | Measured | Status | Code |
|---|---|---|---|---|---|---|
| 1 | Roles per side: contain, then counterattack | analysis | M1C (16 gates) | -136 ±88, then 0 ±88, then -75 ±88 | REJECTED | `ai-model-1c@6645de3d09` |
| 2 | See a kill next turn and buy for it | Dan | KILL_DETECT, KILL_PURCHASE | seen 1 round ahead in 2 of 8 | BUILT, not useful: falls take several rounds and two powers | `ai-strategy@d077411da8` |
| 3 | A forecast of the enemy's biggest push; enemy builds as a warning | analysis | - | offline, negative for attacks from the sea | REJECTED offline | `scratch/ai-push-forecast`, `ai-production-reader` |
| 4 | Directions = routes between factory clusters; weigh them by distance and production | Dan | - | - | NEVER BUILT (only partly in the flow allocator) | - |
| 5 | Take the 50/50 now if waiting is worse | Dan | - | - | NEVER BUILT | - |

## 3.3 Odds and simulation

| # | Idea | By | Gate | Measured | Status | Code |
|---|---|---|---|---|---|---|
| 1 | At least 100 simulations per battle | analysis | ODDS_MORE_RUNS | 0 ±23 | REJECTED | t-champ9, off |
| 2 | Purchase plans on likely, not certain, wins | analysis | PURCHASE_SIM_ODDS | +27 ±14 TUV at round 8 together with 1.1 row 1 | BUILT, parked, never tested alone | t-champ9, off |
| 3 | Retry any dropped attack, not only landings | analysis | ATTACK_READD_DROPPED, ATTACK_SWAP_DROPPED | fires almost never | BUILT | t-champ9, off |

## 3.4 Small finds never built

| # | Idea | By |
|---|---|---|
| 1 | Move existing fighters onto new carriers (a TODO in the code) | forum |
| 2 | An attacker stronger than a fixed margin never considers a retreat | forum |
| 3 | A factory counts twice in the defence value | analysis |
| 4 | Non-combat piles units into captures that won't hold | forum |
| 5 | Support units (headquarters, AA support) are undervalued when buying | forum |
| 6 | Count allied capitals when asking who is cooked first | analysis |

---

# 4. Lessons October paid for

1. **Katas rarely transferred.** Of the gates tested for a gain, the ones that moved games were purchase rules (1.1
   rows 1-6), plus bids and objectives. Move fixes passed their katas and were neutral in games.
2. **Refusing trades costs more than it saves.** Seen three times: TRADE_LEAN_DROP, TRADE_SPARE_TANKS, the Russian front
   stack. Better: the same trade with lighter units.
3. **More capital defence never won games:** seven attempts, all neutral or worse, apart from "don't get cooked".
4. **Human purchases don't help while the moves can't use them.**
5. **Judge by role.** Several rules help one side and hurt the other (can-opener, rear shuffle).

# 5. Not checked

- Suspects in 1.3 are guesses; no game was run for this file.
- December branches (coast-planes, lift-first, fleet-first) come from that session's notes; only their names and results
  were copied, the code was not read.
- `SAVE_UP_CAP` sits in another clone than its notes say; the commit was found, its gate code not read.
- Some studies exist only as finished reports outside the scratch folder and were not read: the study of Dan's first
  game, the kill-clock write-ups, the capital-chain report, the fleet and air plan, the push forecast, the garrison
  check and the production reader. Their numbers here come from READMEs and notes.
