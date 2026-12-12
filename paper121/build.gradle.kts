// DENEYSEL: Aynı Paper kaynağını eski Paper API'sine (1.21.x) karşı derler.
// Kullanım: gradle :paper121:build -PpaperApi=1.21.8-R0.1-SNAPSHOT -PtargetLabel=1.21.8
plugins {
    java
}

val paperApi = (findProperty("paperApi") as String?) ?: "1.21.4-R0.1-SNAPSHOT"
val targetLabel = (findProperty("targetLabel") as String?) ?: "1.21.x"

base {
    archivesName.set("TNTOptimizer-Paper-$targetLabel")
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:$paperApi")
}

sourceSets.main {
    java.srcDir("../common/src/main/java")
    java.srcDir("../paper/src/main/java")
    resources.srcDir("../paper/src/main/resources")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.release.set(21)
}

tasks.processResources {
    val v = project.version.toString()
    inputs.property("version", v)
    filesMatching("plugin.yml") {
        expand(mapOf("version" to v))
        filter { it.replace("api-version: '26.1.2'", "api-version: '1.21'") }
    }
}
