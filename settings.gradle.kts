pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/")
        gradlePluginPortal()
        mavenCentral()
    }
}

rootProject.name = "TNT-Optimizer"

// Ana derleme: paper + fabric (26.1.2).
// Deneysel eski sürüm derlemeleri yalnızca -Plegacy=true ile açılır, ana derlemeyi etkilemez.
val legacy = providers.gradleProperty("legacy").orNull == "true"
if (legacy) {
    include("paper121", "fabric121")
} else {
    include("paper", "fabric")
}
