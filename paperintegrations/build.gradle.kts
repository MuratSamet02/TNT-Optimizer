// PlaceholderAPI + WorldGuard entegrasyonu: AYRI küçük eklenti jar'ı (ana jar'a bağımlılık eklenmez).
// Yalnızca -Pintegrations=true ile açılır:
//   gradle :paperintegrations:build -Pintegrations=true
// Çalışma zamanında TNTOptimizer eklentisine bağlıdır (API: dev.tntoptimizer.api.TntOptimizerApi).
plugins {
    java
}

val papi = (findProperty("papiVersion") as String?) ?: "2.11.7"
val wg = (findProperty("wgVersion") as String?) ?: "7.0.18"

base {
    archivesName.set("TNTOptimizer-Integrations")
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.helpch.at/releases/")
    maven("https://maven.enginehub.org/repo/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.1.2.build.+")
    compileOnly(project(":paper")) // yalnızca API arayüzü için; jar'a dahil edilmez
    compileOnly("me.clip:placeholderapi:$papi")
    compileOnly("com.sk89q.worldguard:worldguard-bukkit:$wg")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.processResources {
    val v = project.version.toString()
    inputs.property("version", v)
    filesMatching("plugin.yml") {
        expand(mapOf("version" to v))
    }
}
