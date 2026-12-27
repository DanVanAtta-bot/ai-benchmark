plugins {
    id("triplea-java-library")
}

dependencies {
    implementation("triplea:game-core")
    implementation("triplea:java-extras")
    implementation(libs.sonatype.goodies.prefs)
}

// Kept as released, so it isn't held to today's lint or formatting.
tasks.withType<Pmd>().configureEach { enabled = false }
tasks.matching { it.name.startsWith("spotless") }.configureEach { enabled = false }
