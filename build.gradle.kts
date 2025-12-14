plugins {
    id("java")
    kotlin("jvm") version "1.9.23"
    //id("net.nuggetmc.java-conventions")
}

val jarName = "TerminatorPlusPlus-" + version;

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

dependencies {
    implementation(project(":TerminatorPlusPlus-Plugin", "reobf"))
    implementation(project(":TerminatorPlusPlus-API"))
}

tasks.processResources {
    val props = mapOf("version" to version)
    inputs.properties(props)
    filteringCharset = Charsets.UTF_8.name() // We want UTF-8 for everything
    filesMatching("plugin.yml") {
        expand(props)
    }
}

tasks.jar {
    duplicatesStrategy = DuplicatesStrategy.INHERIT

    from(configurations.compileClasspath.get().map { if (it.getName().endsWith(".jar")) zipTree(it) else it })
    archiveFileName.set(jarName + ".jar")
}

//TODO currently, the resources are in src/main/resources, because gradle is stubborn and won't include the resources in TerminatorPlus(Plus?)-Plugin/src/main/resources, will need to fix

/*
task copyPlugin(type: Copy) {
    from 'build/libs/' + jarName + '.jar'
    into 'run/plugins'
}
 */

tasks.register("copyPlugin", Copy::class.java) {
    from("build/libs/" + jarName + ".jar")
    into("run/plugins")
}
