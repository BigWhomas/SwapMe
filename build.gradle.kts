plugins {
    java
    id("xyz.jpenilla.run-paper") version "3.2.0"
}

group = "whomas.plugin"
version = "1.2"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/") {
        name = "papermc"
    }
    maven("https://maven.enginehub.org/repo/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
    compileOnly("com.sk89q.worldguard:worldguard-bukkit:7.0.17")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks {
    runServer {
        minecraftVersion("1.21.11")
    }
}

tasks.register<xyz.jpenilla.runpaper.task.RunServer>("runServer26") {
    group = "run paper"
    description = "Runs a Paper 26.3 test server using Java 25."
    minecraftVersion("26.4.1")
    runDirectory.set(layout.projectDirectory.dir("run-26"))
    javaLauncher.set(javaToolchains.launcherFor {
        languageVersion.set(JavaLanguageVersion.of(25))
    })
    pluginJars.from(project.tasks.jar)
}
