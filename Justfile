set shell := ["bash", "-eu", "-o", "pipefail", "-c"]

# Override on the command line, before the recipe, eg: just kata=_pipeline ai=Hard run
ai := "Hard Beta"
kata := "*"
# Parallel games, one JVM each; 0 sizes the pool from cores and free memory
workers := "0"
# No new pair starts after this many minutes (0: none); started pairs finish
minutes := "20"
# true plays each kata's thorough_rounds instead of rounds
thorough := "false"
# The triplea clone to build and freeze from
triplea := "../triplea"
# A stored run folder; a kata stops early once it clearly differs from that run
baseline := ""
# Where the scenarios are: kata, or positions (hand-made, see the positions recipe)
kata_dir := "kata"
# Play each position's first turn from its <answer>.json (good or bad) instead of the AI
answer := ""
# A frozen build (see freeze) to play instead of the current source
build := ""
heap := "2g"
# true makes play-turn save even if part of the script was refused
force := "false"
gradlew := justfile_directory() / "gradlew"
gradle := gradlew + " -q '-Ptriplea=" + triplea + "'"
out := clean(justfile_directory() / "build")
builds := out / "builds"
baseline_arg := if baseline == "" { "" } else { canonicalize(baseline) }
play_command := if build == "" { gradle + " :runner:runBenchmark '-Pai=" + ai + "' '-Pkata=" + kata + "' -Pworkers=" + workers + " -Pminutes=" + minutes + " -Pthorough=" + thorough + " -Pheap=" + heap + " -PkataDir=" + kata_dir + " -Panswer=" + answer + " '-Pbaseline=" + baseline_arg + "'" } else { "java -Xmx" + heap + " -Dai.benchmark.build=" + builds / build + " -cp '" + builds / build / "lib/*' org.triplea.ai.benchmark.runner.BenchmarkMain --kata-dir " + justfile_directory() / kata_dir + " --out " + out + " --ai '" + ai + "' --kata '" + kata + "' --workers " + workers + " --minutes " + minutes + " --thorough " + thorough + " --answer '" + answer + "' --baseline '" + baseline_arg + "'" }
# Runs the runner on a save: <cli><args><cli_end>
cli := if build == "" { gradle + " :runner:cli \"--args=" } else { "java -Xmx" + heap + " -cp '" + builds / build / "lib/*' org.triplea.ai.benchmark.runner.BenchmarkMain " }
cli_end := if build == "" { "\"" } else { "" }
# Hard 16 against itself: how each seat goes when both sides play the same AI
standard := justfile_directory() / "results/baselines/hard-16"
# One run at a time on this box: a second waits for the first. Held until the recipe's shell exits
lock := out / ".run.lock"
take_lock := "mkdir -p '" + out + "'; exec 9>'" + lock + "'; flock -n 9 || { echo 'WAITING for another benchmark run to finish (" + lock + ")' >&2; flock 9; }"
just := just_executable() + " -f " + justfile()
# The overrides a recipe passes on when it calls another
overrides := "ai='" + ai + "' kata='" + kata + "' workers=" + workers + " minutes=" + minutes + " thorough=" + thorough + " heap=" + heap + " baseline='" + baseline + "'"
# Where the runner's replay seams live; triplea before #15225 lacks them
seams := "game-app/game-core/src/main/java/games/strategy/triplea/ai/pro/logging/ProLogUi.java"
# The engine interface that lost its network bridge in triplea #15230; the runner needs it gone
launch_action := "game-app/game-core/src/main/java/games/strategy/engine/framework/startup/launcher/LaunchAction.java"

# Show this help message
help:
    @just --list

# Play {{ai}} on the kata matching {{kata}}, then compare it with the standard baseline; "*" skips "_" kata
run:
    #!/usr/bin/env bash
    set -euo pipefail
    {{take_lock}}
    {{play_command}}
    {{gradle}} :analysis:tabulate
    [ ! -d '{{standard}}' ] || {{gradle}} :analysis:tabulate "-PrunDirs={{standard}},$(<'{{out}}/LATEST')"

# Play {{ai}} on the hand-made positions matching {{kata}}, then show how often each AI met each goal
positions:
    #!/usr/bin/env bash
    set -euo pipefail
    {{take_lock}}
    {{just}} {{overrides}} triplea='{{triplea}}' build='{{build}}' answer='{{answer}}' kata_dir=positions play
    {{just}} triplea='{{triplea}}' passes

# How often each AI met each position's goal and the mean TUV its battles won, by its latest run on each triplea commit
passes:
    @{{just}} triplea='{{triplea}}' db "with latest as (select kata, ai, coalesce(answer, '') answer, git_sha, max(run) run from games join runs using (run) where goal_met is not null group by 1, 2, 3, 4) select kata position, ai || iif(answer = '', '', ', ' || answer || ' answer') player, substr(git_sha, 1, 7) triplea, sum(goal_met) || ' of ' || count(*) passed, iif(count(tuv_swing) = 0, '', printf('%+.1f ± %.1f', avg(tuv_swing), 1.96 * sqrt(max(0, avg(tuv_swing * tuv_swing) - avg(tuv_swing) * avg(tuv_swing)) / max(1, count(*) - 1)))) tuv_swing from latest join games using (run, kata) where goal_met is not null group by run, kata order by 1, answer, 2, run"

# Cut <player>'s turn in <round> of a saved game down to drafts/<name>, keeping the blunder {{ai}} made; needs build=<name>. <goal>: what the game missed, eg '{place: 7 Sea Zone, attacked: true, max_lost: {carrier: 0}}'
cut-position save round player name goal:
    #!/usr/bin/env bash
    set -euo pipefail
    [ -d '{{builds}}/{{build}}/lib' ] || { echo "name a frozen build to play: just build=<name> cut-position ... (see freeze)" >&2; exit 1; }
    {{take_lock}}
    java -Xmx{{heap}} '-Dai.benchmark.build={{builds}}/{{build}}' -cp '{{builds}}/{{build}}/lib/*' org.triplea.ai.benchmark.runner.BenchmarkMain --kata-dir '{{justfile_directory()}}/kata' --drafts '{{justfile_directory()}}/drafts' --out '{{out}}' --ai '{{ai}}' --workers {{ if workers == "0" { "3" } else { workers } }} --cut {{quote(save)}} --round {{round}} --player {{quote(player)}} --name {{quote(name)}} --goal {{quote(goal)}}

# Play a hand-made position yourself in the TripleA client, all sides
open-position name: (show-position name "")

# Watch {{ai}} play all sides of a hand-made position in the TripleA client
watch-position name: (show-position name ai)

[private]
show-position name player:
    @{{gradle}} :runner:saveStart -PkataDir=positions "-Pkata={{name}}" "-Pai={{player}}" "-Pfile={{out}}/positions/{{name}}.tsvg"
    @{{triplea / "gradlew"}} -q -p {{triplea}} :game-headed:run --args="{{out}}/positions/{{name}}.tsvg"

# Print a saved game: whose turn, the board, and what happened since that player's last turn
show-save save:
    @{{cli}}--show-save '{{absolute_path(save)}}'{{cli_end}}

# Play the one turn <save> waits for, by Hard Beta (of build=<name>, else the source) or from <script>, and write <out> for the client. A refused action writes nothing, unless force=true
play-turn save out script="":
    @{{cli}}--play-turn '{{absolute_path(save)}}' --to '{{absolute_path(out)}}' --force {{force}}{{ if script == "" { "" } else { " --script '" + absolute_path(script) + "'" } }}{{cli_end}}

# Like play-turn, with other dice and nothing written
dry-run save script="":
    @{{cli}}--play-turn '{{absolute_path(save)}}'{{ if script == "" { "" } else { " --script '" + absolute_path(script) + "'" } }}{{cli_end}}

# What two plays of the same turn did differently: purchases, moves, placements and how battles ended
compare-turns first second:
    @{{cli}}--compare-turns '{{absolute_path(first)}}' --with '{{absolute_path(second)}}'{{cli_end}}

# The lines about <territory> in the AI's log of a turn that play-turn wrote, by step
why out territory:
    @awk -v name={{quote(territory)}} '/^===/ { step = $0; next } index($0, name) { if (step) print step; step = ""; print }' '{{out}}.log'

# Play without tabulating or locking: the caller holds the run lock
[private]
play:
    @{{play_command}}

# Freeze each triplea revision (a rev in {{triplea}}, or pr/<n> for a PR's head), play them in turn, tabulate against the first
compare +revs:
    #!/usr/bin/env bash
    set -euo pipefail
    {{take_lock}}
    dirs=()
    base=''
    runner=$(git -C '{{justfile_directory()}}' rev-parse --short=7 HEAD:runner)-$(git -C '{{justfile_directory()}}' rev-parse --short=7 HEAD:hard16)
    [ -z "$(git -C '{{justfile_directory()}}' status --porcelain runner hard16)" ] || runner+=-dirty
    for rev in {{revs}}; do
      if [[ $rev == pr/* ]]; then
        git -C '{{triplea}}' fetch -q origin "pull/${rev#pr/}/head"
        rev=FETCH_HEAD
      elif [[ $rev == origin/* ]]; then
        git -C '{{triplea}}' fetch -q origin
      fi
      sha=$(git -C '{{triplea}}' rev-parse --short=7 "$rev^{commit}")
      if [ -z "$base" ]; then
        base=$sha
      else
        behind=$(git -C '{{triplea}}' rev-list --count "$sha..$base")
        [ "$behind" = 0 ] || echo "NOTE $sha lacks $behind commit(s) of $base: the difference includes theirs. Compare with their merge base, or rebase, to see $sha alone." >&2
      fi
      clone='{{out}}'/clones/$sha
      if [ ! -d "$clone" ]; then
        rm -rf "$clone.part"
        git clone -q --shared --no-checkout '{{triplea}}' "$clone.part"
        git -C "$clone.part" checkout -q --detach "$sha"
        mv "$clone.part" "$clone"
      fi
      name=$sha-$runner
      [[ -f '{{builds}}'/$name/build.properties && $runner != *-dirty ]] || {{just}} triplea="$clone" freeze "$name"
      {{just}} {{overrides}} build="$name" play
      dirs+=("$(<'{{out}}/LATEST')")
    done
    {{just}} triplea='{{triplea}}' tabulate "${dirs[@]}"

# Freeze the runner and engine as built now, to play later with build=<name> (default: the commit)
freeze name=`git -C {{triplea}} rev-parse --short HEAD`:
    @grep -qs setLogSink '{{triplea / seams}}' || { echo "{{triplea}} predates triplea #15225 (0408bdc8a2), whose replay seams the runner needs: cherry-pick it there" >&2; exit 1; }
    @! grep -qs ClientNetworkBridge '{{triplea / launch_action}}' || { echo "{{triplea}} predates triplea #15230 (dd8130fef9), which this runner compiles against: freeze it with the runner from ai-benchmark da7df87 (see README.md)" >&2; exit 1; }
    @{{gradle}} :runner:freeze "-PbuildName={{name}}"
    @printf 'git_sha=%s\ngit_describe=%s\ngit_dirty=%s\n' "$(git -C {{triplea}} rev-parse HEAD)" "$(git -C {{triplea}} describe --tags --always)" "$([ -z "$(git -C {{triplea}} status --porcelain --untracked-files=no)" ] && echo false || echo true)" > "{{builds / name}}/build.properties"
    @echo "FROZEN {{builds / name}}"

# List the kata found and their limits
list:
    @{{gradle}} :runner:listKata

# Compare run folders' raw data; each run after the first is shown as a difference from it
tabulate +dirs:
    @{{gradle}} :analysis:tabulate "-PrunDirs=$(realpath {{dirs}} | paste -sd,)"

# Where every AI stands: each stored run that played against Hard 16, compared with the standard baseline
standings:
    #!/usr/bin/env bash
    set -euo pipefail
    dirs='{{standard}}'
    for run in '{{justfile_directory()}}'/results/baselines/*/run.json; do
      dir=$(dirname "$run")
      [ "$dir" = '{{standard}}' ] || ! grep -q '"reference_ai": "Hard 16"' "$run" || dirs+=,$dir
    done
    [[ $dirs == *,* ]] || { echo "no stored run played against Hard 16 yet, besides the baseline" >&2; exit 1; }
    {{gradle}} :analysis:tabulate "-PrunDirs=$dirs"

# Load every stored and local run into build/benchmarks.db (SQLite); with a query, print its rows
db $query="":
    @{{gradle}} :analysis:database

# The unforced battles a run lost by the most TUV: which, and the save to open. <run> is part of its folder's name
worst run n="10":
    @{{just}} triplea='{{triplea}}' db "select game, round, power, iif(seat_attacks, 'attacks ', 'attacked in ') || place battle, net net_tuv, lost, killed, coalesce(save, '-') save from battles join games using (run, game) join runs using (run) where dir like '%{{run}}%' and lopsided and not forced order by net desc limit {{n}}"

# Add the battles to a finished run recorded without them (before Dec 27, 2026), from its saves
battles run:
    @{{gradle}} :runner:battles "-PrunDir=$(realpath '{{run}}')"

# Copy a run from build/ into results/baselines/<name>, without logs or steps; refuses a dirty run
keep run name:
    @[ -f "{{run}}/run.json" ] || { echo "{{run}} is not a run folder" >&2; exit 1; }
    @if grep -Eq '"(git|benchmark)_dirty": true' "{{run}}/run.json"; then echo "dirty run, not kept" >&2; exit 1; fi
    @mkdir -p "results/baselines/{{name}}"
    @cp "{{run}}"/{run.json,games.jsonl,snapshots.jsonl} "results/baselines/{{name}}/"

# Open a kata's start file (map XML or save) in the TripleA client
open name:
    @{{triplea / "gradlew"}} -q -p {{triplea}} :game-headed:run --args="{{absolute_path("kata" / name)}}/$(grep -oE '(map|save): *[^ ,}#]+' kata/{{name}}/kata.yaml | head -1 | sed -E 's/^[a-z]+: *//')"
