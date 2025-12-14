plugins {
    `java-library`
    kotlin("jvm") version "1.9.23"
    id("io.papermc.paperweight.userdev") version "1.7.5" // version "2.0.0-beta.12"
    //id("net.nuggetmc.java-conventions")
}

group = "net.nuggetmc"

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.1-R0.1-SNAPSHOT") // 1.21.4-R0.1-SNAPSHOT
    paperweight.paperDevBundle("1.21.1-R0.1-SNAPSHOT")
    //paperweightDevBundle("io.papermc.paperweight.userdev:1.21.1-R0.1-SNAPSHOT")

    //add the TerminatorPlusPlus-API module
    implementation(project(":TerminatorPlusPlus-API"))
}

repositories {
    mavenCentral()
    maven {
        name = "papermc"
        url = uri("https://repo.papermc.io/repository/maven-public/")
    }
}

tasks {
    // Configure reobfJar to run when invoking the build task
    assemble {
        dependsOn(reobfJar)
    }

    compileJava {
        options.encoding = Charsets.UTF_8.name() // We want UTF-8 for everything

        // Set the release flag. This configures what version bytecode the compiler will emit, as well as what JDK APIs are usable.
        // See https://openjdk.java.net/jeps/247 for more information.
        options.release.set(21)
    }
    javadoc {
        options.encoding = Charsets.UTF_8.name() // We want UTF-8 for everything
    }
    processResources {
        filteringCharset = Charsets.UTF_8.name() // We want UTF-8 for everything
    }

    /*
    reobfJar {
      // This is an example of how you might change the output location for reobfJar. It's recommended not to do this
      // for a variety of reasons, however it's asked frequently enough that an example of how to do it is included here.
      outputJar.set(layout.buildDirectory.file("libs/PaperweightTestPlugin-${project.version}.jar"))
    }
     */
}
