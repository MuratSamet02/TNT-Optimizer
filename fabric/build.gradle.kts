plugins {
    java
    id("net.fabricmc.fabric-loom") version "1.15-SNAPSHOT"
}

base {
    archivesName.set("TNTOptimizer-Fabric")
}

repositories {
    maven("https://maven.terraformersmc.com/releases/")
}

dependencies {
    "minecraft"("com.mojang:minecraft:26.1.2")
    implementation("net.fabricmc:fabric-loader:0.19.3")
    // Mod Menu yalnızca derleme için; pakete eklenmez, oyunda zorunlu değildir.
    compileOnly("com.terraformersmc:modmenu:18.0.0-beta.1") {
        isTransitive = false
    }
}

sourceSets.main {
    java.srcDir("../common/src/main/java")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.release.set(25)
}

tasks.processResources {
    val v = project.version.toString()
    inputs.property("version", v)
    filesMatching("fabric.mod.json") {
        expand(mapOf("version" to v))
    }
}
