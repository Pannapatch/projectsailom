
plugins {
    id("java")
    id("application")
    id("org.openjfx.javafxplugin") version "0.1.0"
}

group = "progmeth_2026_1"
version = "1.0"

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

javafx {
    version = "25.0.5"
    modules = listOf(
        "javafx.controls",
        "javafx.fxml",
        "javafx.media"
    )
}

application {
    mainClass.set("main.Launcher")
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

val runtimeClasspath = configurations.getByName("runtimeClasspath")

tasks.jar {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    // Include compiled application classes and resources
    from(sourceSets.main.get().output)

    // Include JavaFX and other runtime dependencies
    from({
        runtimeClasspath
            .filter { it.name.endsWith(".jar") }
            .map { zipTree(it) }
    })

    // Remove duplicate signatures and module descriptors
    exclude(
        "META-INF/*.SF",
        "META-INF/*.DSA",
        "META-INF/*.RSA",
        "module-info.class"
    )

    manifest {
        attributes(
            "Main-Class" to "main.Launcher"
        )
    }

    archiveFileName.set(
        "${project.name}-${project.version}.jar"
    )
}
