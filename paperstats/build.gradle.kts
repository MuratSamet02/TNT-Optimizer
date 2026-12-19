// Paper eklentisinin bStats'lı sürümü. Yalnızca -Pbstats=true ile açılır:
//   gradle :paperstats:build -Pbstats=true
// Aynı kaynaktan derlenir; bStats paketi "dev.tntoptimizer.shaded.bstats" altına taşınır (relocation).
plugins {
    java
    id("com.gradleup.shadow") version "9.4.1"
}

base {
    archivesName.set("TNTOptimizer-Paper")
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.1.2.build.+")
    implementation("org.bstats:bstats-bukkit:3.1.0")
}

sourceSets.main {
    java.srcDir("../common/src/main/java")
    java.srcDir("../paper/src/main/java")
    resources.srcDir("../paper/src/main/resources")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.jar {
    archiveClassifier.set("plain")
}

tasks.shadowJar {
    archiveClassifier.set("")
    relocate("org.bstats", "dev.tntoptimizer.shaded.bstats")
}

tasks.processResources {
    val v = project.version.toString()
    inputs.property("version", v)
    filesMatching("plugin.yml") {
        expand(mapOf("version" to v))
    }
}
