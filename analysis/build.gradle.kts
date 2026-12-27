plugins {
    id("triplea-java-library")
}

// Reads only the runner's raw data files, never the engine, so any run folder can be re-analysed.
dependencies {
    compileOnly(libs.jsr305)
    runtimeOnly("org.xerial:sqlite-jdbc:3.55.0.0")
}

val outRoot = rootProject.layout.projectDirectory.dir("build").asFile.absolutePath
val results = rootProject.layout.projectDirectory.dir("results").asFile.absolutePath

tasks.register<JavaExec>("tabulate") {
    group = "ai benchmark"
    description = "Compares run folders' raw data (-PrunDirs=a,b,..., default: latest run)."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass = "org.triplea.ai.benchmark.tabulator.TabulatorMain"
    systemProperty("out", outRoot)
    args(providers.gradleProperty("runDirs").getOrElse("$outRoot/LATEST").split(","))
}

tasks.register<JavaExec>("database") {
    group = "ai benchmark"
    description = "Loads every stored and local run into build/benchmarks.db (the environment variable query prints a query's rows)."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass = "org.triplea.ai.benchmark.tabulator.RunDatabase"
    jvmArgs("--enable-native-access=ALL-UNNAMED")
    systemProperty("query", providers.environmentVariable("query").getOrElse(""))
    args("$outRoot/benchmarks.db", "$results/baselines", "$results/experiments", outRoot)
}
