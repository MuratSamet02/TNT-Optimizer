import io.papermc.hangarpublishplugin.model.Platforms

plugins {
    id("io.papermc.hangar-publish-plugin") version "0.1.2"
}

// Girdiler (publish.yml verir): -PjarPath=... -PpubVersion=... -PchangelogFile=... -Pchannel=... -PhangarSlug=...
val jarPath = findProperty("jarPath") as String
val pubVersion = findProperty("pubVersion") as String
val channelName = (findProperty("channel") as String?) ?: "Snapshot"
val slug = findProperty("hangarSlug") as String
val changelogFile = findProperty("changelogFile") as String?

hangarPublish {
    publications.register("plugin") {
        version.set(pubVersion)
        id.set(slug)
        channel.set(channelName)
        if (changelogFile != null) changelog.set(file(changelogFile).readText())
        apiKey.set(System.getenv("HANGAR_API_TOKEN"))
        platforms {
            register(Platforms.PAPER) {
                jar.set(file(jarPath))
                platformVersions.set(listOf("26.1.2"))
            }
        }
    }
}
