// DENEYSEL: Folia için sade sürüm. Aynı Paper kaynağının yalnızca ayar/olay yardımcılarını kullanır;
// motor Folia'ya özel (FoliaExplosions). Yalnızca -Pfolia=true ile açılır:
//   gradle :paperfolia:build -Pfolia=true
plugins {
    java
}

base {
    archivesName.set("TNTOptimizer-Folia")
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.1.2.build.+")
}

sourceSets.main {
    java.srcDir("../common/src/main/java")
    java.srcDir("../paper/src/main/java")
    java.exclude("**/TntOptimizerPlugin.java", "**/Explosions.java", "**/SettingsGui.java", "**/PaperProbe.java", "**/ApiImpl.java")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.processResources {
    from("../paper/src/main/resources/config.yml")
    val v = project.version.toString()
    inputs.property("version", v)
    filesMatching("plugin.yml") {
        expand(mapOf("version" to v))
    }
}
