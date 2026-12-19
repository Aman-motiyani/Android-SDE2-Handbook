plugins { kotlin("jvm") }
kotlin {
    jvmToolchain(17)
    val assignments = rootProject.file("assignments").listFiles().orEmpty().filter { it.isDirectory }
    sourceSets["main"].kotlin.srcDirs(assignments.map { it.resolve("core") })
    sourceSets["test"].kotlin.srcDirs(assignments.map { it.resolve("test") })
}
dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")
    testImplementation(kotlin("test-junit"))
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
}
