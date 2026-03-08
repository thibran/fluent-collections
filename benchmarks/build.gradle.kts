plugins {
    id("java")
}

repositories {
    mavenCentral()
}

dependencies {
    // Depend on the main fluent-collections library (root project)
    implementation(project(":"))

    // Nullness annotations (match main project)
    implementation("org.jspecify:jspecify:1.0.0")

    // JMH for microbenchmarks
    implementation("org.openjdk.jmh:jmh-core:1.37")
    annotationProcessor("org.openjdk.jmh:jmh-generator-annprocess:1.37")

    // Test dependencies (optional, for helper tests if needed)
    testImplementation(platform("org.junit:junit-bom:6.0.3"))
    testImplementation("org.junit.jupiter:junit-jupiter-api")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

tasks.test {
    useJUnitPlatform()
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(
        listOf(
            "-Xlint:unchecked",
            "-Xlint:deprecation"
        )
    )
}

// Convenience task to run all JMH benchmarks:
// ./gradlew :benchmarks:jmh
tasks.register<JavaExec>("jmh") {
    group = "benchmark"
    description = "Runs JMH benchmarks in the benchmarks module."
    mainClass.set("org.openjdk.jmh.Main")
    classpath = sourceSets["main"].runtimeClasspath
}

