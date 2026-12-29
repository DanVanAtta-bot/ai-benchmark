plugins {
    id("triplea-java-library")
}

dependencies {
    implementation(project(":hard16"))
    implementation("triplea:game-core")
    implementation("triplea:java-extras")
    implementation(libs.sonatype.goodies.prefs)
}

// The tests load the hand-made positions and the maps those share with the kata.
tasks.test {
    inputs.files(rootProject.files("positions", "kata")).withPathSensitivity(PathSensitivity.RELATIVE)
}

val kataDir = rootProject.layout.projectDirectory.dir(providers.gradleProperty("kataDir").getOrElse("kata")).asFile.absolutePath
// A fixed path rather than the build directory, which a Gradle init script may relocate.
val outRoot = rootProject.layout.projectDirectory.dir("build").asFile.absolutePath

tasks.register<JavaExec>("runBenchmark") {
    group = "ai benchmark"
    description = "Plays the matching kata and writes the raw data (-Pai=, -Pkata=, -Pheap=, -Pworkers=, -Pminutes=, -Pthorough=, -Pbaseline=, -Panswer=, -PkataDir=)."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass = "org.triplea.ai.benchmark.runner.BenchmarkMain"
    workingDir = rootDir
    maxHeapSize = providers.gradleProperty("heap").getOrElse("2g")
    args(
        "--kata-dir", kataDir,
        "--out", outRoot,
        "--ai", providers.gradleProperty("ai").getOrElse("Hard Beta"),
        "--kata", providers.gradleProperty("kata").getOrElse("*"),
        "--workers", providers.gradleProperty("workers").getOrElse("0"),
        "--minutes", providers.gradleProperty("minutes").getOrElse("20"),
        "--thorough", providers.gradleProperty("thorough").getOrElse("false"),
        "--baseline", providers.gradleProperty("baseline").getOrElse(""),
        "--answer", providers.gradleProperty("answer").getOrElse(""),
        "--triplea", providers.gradleProperty("triplea").getOrElse("../triplea"),
    )
}

// A frozen copy of the runner and the engine it plays, so games can run from it while the source
// tree changes; see the Justfile's freeze and build=.
tasks.register<Sync>("freeze") {
    group = "ai benchmark"
    description = "Copies the runner's classpath to build/ai-benchmark/builds/<-PbuildName>/lib."
    val name = providers.gradleProperty("buildName")
    from(tasks.named("jar"))
    from(configurations.named("runtimeClasspath"))
    into(name.map { "$outRoot/builds/$it/lib" })
}

tasks.register<JavaExec>("saveStart") {
    group = "ai benchmark"
    description = "Writes a kata's start position as a save (-Pkata=, -Pfile=, -PkataDir=, -Pai= to let an AI play every side)."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass = "org.triplea.ai.benchmark.runner.BenchmarkMain"
    args(
        "--kata-dir", kataDir,
        "--kata", providers.gradleProperty("kata").getOrElse(""),
        "--save-start", providers.gradleProperty("file").getOrElse(""),
        "--ai", providers.gradleProperty("ai").getOrElse(""),
    )
}

tasks.register<JavaExec>("battles") {
    group = "ai benchmark"
    description = "Adds the battles to a finished run recorded without them, from its saves (-PrunDir=)."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass = "org.triplea.ai.benchmark.runner.BenchmarkMain"
    args("--kata-dir", kataDir, "--battles", providers.gradleProperty("runDir").getOrElse(""))
}

tasks.register<JavaExec>("listKata") {
    group = "ai benchmark"
    description = "Lists the kata found and their limits."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass = "org.triplea.ai.benchmark.runner.BenchmarkMain"
    args("--kata-dir", kataDir, "--list")
}

tasks.register<JavaExec>("showSave") {
    group = "ai benchmark"
    description = "Prints a saved game: the board, and what happened since the next player's last turn (-Psave=)."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass = "org.triplea.ai.benchmark.runner.BenchmarkMain"
    args("--kata-dir", kataDir, "--show-save", providers.gradleProperty("save").getOrElse(""))
}

tasks.register<JavaExec>("playTurn") {
    group = "ai benchmark"
    description = "Plays the next player's turn of a saved game (-Psave=, -Pto= or nothing for a dry run, -Pscript=, -Pforce=)."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass = "org.triplea.ai.benchmark.runner.BenchmarkMain"
    maxHeapSize = "2g"
    args(
        "--kata-dir", kataDir,
        "--play-turn", providers.gradleProperty("save").getOrElse(""),
        "--to", providers.gradleProperty("to").getOrElse(""),
        "--script", providers.gradleProperty("script").getOrElse(""),
        "--force", providers.gradleProperty("force").getOrElse("false"),
    )
}
