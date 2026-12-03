import org.gradle.api.tasks.testing.logging.TestExceptionFormat

plugins {
    java
    application
    alias(libs.plugins.vaadin)
}

defaultTasks("clean", "build")

repositories {
    mavenCentral()
}

// A Heroku buildpack, v-herd.app's included, runs `./gradlew stage`: production keyed on that task's
// name keeps `./gradlew run` a development build, and `-Pvaadin.productionMode` still wins for any
// task. Above `dependencies`, which reads it to leave out vaadin-dev.
vaadin {
    productionMode = gradle.startParameter.taskNames.contains("stage")
}

dependencies {
    // Vaadin
    implementation(libs.vaadin.core)
    if (!vaadin.effective.productionMode.get()) {
        implementation(libs.vaadin.dev)
    }

    // Vaadin-Boot
    implementation(libs.vaadin.boot)

    implementation(libs.jetbrains.annotations)

    // logging
    // currently we are logging through the SLF4J API to SLF4J-Simple. See src/main/resources/simplelogger.properties file for the logger configuration
    implementation(libs.slf4j.simple)

    // Fast Vaadin unit-testing with Karibu-Testing: https://github.com/mvysny/karibu-testing
    testImplementation(libs.karibu.testing)
    testImplementation(libs.junit)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

tasks.withType<Test> {
    useJUnitPlatform()
    testLogging {
        exceptionFormat = TestExceptionFormat.FULL
        showCauses = true
    }
}

application {
    mainClass = "com.vaadin.starter.skeleton.Main"
}

// What a Heroku buildpack runs; the Procfile starts what it installs. The group is load-bearing:
// Heroku's Cloud Native Gradle buildpack finds the task through `./gradlew tasks`, which lists
// grouped tasks only.
tasks.register("stage") {
    group = "build"
    description = "Installs the app built for production, for a Heroku buildpack"
    dependsOn(tasks.installDist)
}

// The doc-layer checks (AGENTS.md, "Design docs"). They need a git checkout and the git binary,
// so a ZIP download and the Docker build skip them; CI also runs them in a job of their own.
val canRunTripwires = file(".git").exists() &&
        System.getenv("PATH").orEmpty().split(File.pathSeparator).any { File(it, "git").canExecute() }
val verifyDesignTripwires: TaskProvider<Exec> = tasks.register<Exec>("verifyDesignTripwires") {
    group = "verification"
    description = "Runs design/verify_design_tripwires.sh"
    onlyIf("needs a git checkout and git on the PATH") { canRunTripwires }
    commandLine("bash", "design/verify_design_tripwires.sh")
}
tasks.check { dependsOn(verifyDesignTripwires) }
