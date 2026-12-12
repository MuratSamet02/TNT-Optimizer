// DENEYSEL: Aynı Fabric kaynağını eski (obfuscated) 1.21.x sürümlerine karşı derler.
// Yalnızca -Plegacy=true ile açılır. Örnek:
//   gradle :fabric121:build -Plegacy=true -PmcVersion=1.21.8 -PmodmenuVersion=15.0.0
plugins {
    java
    id("fabric-loom") version "1.15-SNAPSHOT"
}

val mc = (findProperty("mcVersion") as String?) ?: "1.21.4"
val loader = (findProperty("loaderVersion") as String?) ?: "0.18.4"
val modmenu = (findProperty("modmenuVersion") as String?) ?: "13.0.3"

base {
    archivesName.set("TNTOptimizer-Fabric-$mc")
}

repositories {
    maven("https://maven.terraformersmc.com/releases/")
}

dependencies {
    "minecraft"("com.mojang:minecraft:$mc")
    "mappings"(loom.officialMojangMappings())
    "modImplementation"("net.fabricmc:fabric-loader:$loader")
    "modCompileOnly"("com.terraformersmc:modmenu:$modmenu") {
        isTransitive = false
    }
}

sourceSets.main {
    java.srcDir("../common/src/main/java")
    java.srcDir("../fabric/src/main/java")
    resources.srcDir("../fabric/src/main/resources")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.release.set(21)
}

tasks.processResources {
    val v = project.version.toString()
    inputs.property("version", v)
    filesMatching("fabric.mod.json") {
        expand(mapOf("version" to v))
        filter {
            it.replace("\"minecraft\": \"26.1.x\"", "\"minecraft\": \"$mc\"")
                .replace("\">=25\"", "\">=21\"")
        }
    }
}
