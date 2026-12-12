pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/")
        gradlePluginPortal()
        mavenCentral()
    }
}

rootProject.name = "TNT-Optimizer"

// Ana derleme: paper + fabric (26.1.2).
// Deneysel derlemeler yalnızca ilgili özellik açılınca dahil edilir; ana derlemeyi etkilemez:
//   -Plegacy=true    -> paper121 + fabric121 (1.21.x)
//   -Pneoforge=true  -> neoforge (26.1.2)
//   -Pfolia=true     -> paperfolia (26.1.2)
fun flag(name: String) = providers.gradleProperty(name).orNull == "true"

when {
    flag("legacy") -> include("paper121", "fabric121")
    flag("neoforge") -> include("neoforge")
    flag("folia") -> include("paperfolia")
    else -> include("paper", "fabric")
}
