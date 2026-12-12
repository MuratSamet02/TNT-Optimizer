// DENEYSEL: Aynı Fabric kaynağını (Fabric'e özel iki sınıf hariç) NeoForge 26.1.2 için derler.
// Yalnızca -Pneoforge=true ile açılır:  gradle :neoforge:build -Pneoforge=true
plugins {
    java
    id("net.neoforged.moddev") version "2.0.141"
}

base {
    archivesName.set("TNTOptimizer-NeoForge")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

val nfVersion = (findProperty("neoVersion") as String?) ?: "26.1.2.12-beta"

neoForge {
    version.set(nfVersion)
}

sourceSets.main {
    java.srcDir("../common/src/main/java")
    java.srcDir("../fabric/src/main/java")
    java.exclude("**/TntOptimizerMod.java", "**/ModMenuIntegration.java")
    resources.srcDir("../fabric/src/main/resources")
    resources.exclude("fabric.mod.json")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.processResources {
    val v = project.version.toString()
    inputs.property("mod_version", v)
    filesMatching("META-INF/neoforge.mods.toml") {
        expand(mapOf("mod_version" to v))
    }
}
