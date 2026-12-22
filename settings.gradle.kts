pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/")
        gradlePluginPortal()
        mavenCentral()
        maven("https://maven.minecraftforge.net/") // ForgeGradle (yalnızca -Pforge=true için gerekir)
    }
}

rootProject.name = "TNT-Optimizer"

// Ana derleme: paper + fabric (26.1.2).
// Deneysel/ek derlemeler yalnızca ilgili özellik açılınca dahil edilir; ana derlemeyi etkilemez:
//   -Plegacy=true    -> paper121 + fabric121 (1.21.x)
//   -Pneoforge=true  -> neoforge (26.1.2)
//   -Pforge=true     -> forge (26.1.2)
//   -Pfolia=true     -> paperfolia (26.1.2)
//   -Pbstats=true    -> paperstats (bStats'lı Paper jar)
//   -Pintegrations=true -> paperintegrations (PlaceholderAPI + WorldGuard, ayrı eklenti jar'ı)
fun flag(name: String) = providers.gradleProperty(name).orNull == "true"

when {
    flag("legacy") -> include("paper121", "fabric121")
    flag("neoforge") -> include("neoforge")
    flag("forge") -> include("forge")
    flag("folia") -> include("paperfolia")
    flag("bstats") -> include("paperstats")
    flag("integrations") -> include("paper", "paperintegrations")
    else -> include("paper", "fabric")
}
