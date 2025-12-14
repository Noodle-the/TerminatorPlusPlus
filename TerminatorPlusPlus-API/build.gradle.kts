plugins {
    id("java")
    kotlin("jvm") version "1.9.23"
    //id("net.nuggetmc.java-conventions")
}

group = "net.nuggetmc"

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.1-R0.1-SNAPSHOT") // 1.21.4-R0.1-SNAPSHOT
    compileOnly("com.mojang:authlib:3.2.38")
}

repositories {
    mavenCentral()
    maven {
        name = "papermc"
        url = uri("https://repo.papermc.io/repository/maven-public/")
    }
    maven {
        name = "minecraft-repo"
        url = uri("https://libraries.minecraft.net/")
    }
}
