# Publishing to Modrinth / Hangar (manual, opt-in)

`.github/workflows/publish.yml` runs **only** when you start it by hand (Actions → "Publish (Modrinth / Hangar)" → Run workflow) or push a tag named `publish-v*`. It never runs on a normal push.

It uploads the jars already attached to the GitHub release (`paper-vX` / `fabric-vX`); it does not rebuild.

## One-time setup
1. Create the projects on Modrinth (one for Paper, one for Fabric) and on Hangar (Paper).
2. Repository **secrets**: `MODRINTH_TOKEN` (Modrinth PAT with create-version scope), `HANGAR_API_TOKEN` (Hangar key with `create_version`).
3. Repository **variables**: `MODRINTH_ID_PAPER`, `MODRINTH_ID_FABRIC` (project IDs), `HANGAR_SLUG` (project name).
4. Hangar: create the channel you pass in (`Snapshot` by default) once on the project's channel page.

A target with a missing secret/variable is skipped silently. Version type defaults to `beta` because builds are not field-verified; choose `release` when you are happy with them.

Tools: Modrinth via [Kir-Antipov/mc-publish v3.3](https://github.com/Kir-Antipov/mc-publish); Hangar via the official [hangar-publish-plugin](https://github.com/HangarMC/hangar-publish-plugin) in the isolated `tools/publish` Gradle project.
