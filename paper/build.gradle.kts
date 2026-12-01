import io.papermc.paperweight.userdev.ReobfArtifactConfiguration
import xyz.jpenilla.resourcefactory.bukkit.BukkitPluginYaml
import xyz.jpenilla.runpaper.task.RunServer

plugins {
  id("mapsquared.platform")
  id("io.papermc.paperweight.userdev")
  alias(libs.plugins.run.paper)
  alias(libs.plugins.hangar.publish)
  alias(libs.plugins.resource.factory.bukkit)
}

val minecraftVersion = providers.gradleProperty("minecraftVersion").orElse(libs.versions.minecraft)
val paperVersion = providers.gradleProperty("paperVersion").orElse(libs.versions.paper)
val plainMinecraftVersion = minecraftVersion.get()
  .split("[.-]".toRegex())
  .mapNotNull { s -> s.toIntOrNull() }
  .joinToString(".")

repositories {
  maven("https://maven.enginehub.org/repo/") {
    content {
      includeGroup("com.sk89q.worldguard")
      includeGroup("com.sk89q.worldguard.worldguard-libs")
      includeGroup("com.sk89q.worldedit")
      includeGroupByRegex("org\\.enginehub.*")
    }
  }
  maven("https://jitpack.io") {
    content {
      includeGroup("com.github.GriefPrevention")
    }
  }
}

dependencies {
  paperweight.paperDevBundle(paperVersion.get())

  compileOnly("com.sk89q.worldguard:worldguard-bukkit:7.0.21") { isTransitive = false }
  compileOnly("com.sk89q.worldguard:worldguard-core:7.0.21") { isTransitive = false }
  compileOnly("com.sk89q.worldedit:worldedit-bukkit:7.4.6") { isTransitive = false }
  compileOnly("com.sk89q.worldedit:worldedit-core:7.4.6") { isTransitive = false }
  compileOnly("com.github.GriefPrevention:GriefPrevention:16.18.2")

  implementation(projects.mapsquaredCommon)

  implementation(libs.cloudPaper)
  implementation(libs.bStatsBukkit)

  testImplementation(platform(libs.junitBom))
  testImplementation(libs.junitJupiter)
  testRuntimeOnly(libs.junitLauncher)
}

tasks {
  jar {
    manifest {
      attributes("mapsquared-target-minecraft-version" to minecraftVersion.get())
    }
  }
  shadowJar {
    archiveFileName = productionJarName(minecraftVersion)
    listOf(
      "org.incendo.cloud",
      "io.leangen.geantyref",
      "org.bstats",
      "jakarta.inject",
      "com.google.inject",
      "org.aopalliance",
    ).forEach(::reloc)
  }
  withType<RunServer>().configureEach {
    runProps(layout, providers).forEach { (key, value) ->
      systemProperty(key, value)
    }
  }
}

mapsquaredPlatform.productionJar = tasks.shadowJar.flatMap { it.archiveFile }

runPaper.folia.registerTask()

tasks.test {
  useJUnitPlatform()
}

paperweight {
  injectPaperRepository = false
  reobfArtifactConfiguration = ReobfArtifactConfiguration.MOJANG_PRODUCTION
}

bukkitPluginYaml {
  name = "MapSquared"
  main = "io.github.cosmicfi.mapsquared.paper.MapSquaredPaperBootstrap"
  load = BukkitPluginYaml.PluginLoadOrder.STARTUP
  authors = listOf("cosmic-fi")
  website = githubUrl
  apiVersion = plainMinecraftVersion
  foliaSupported = true
  softDepend.addAll("WorldGuard", "GriefPrevention")
}

hangarPublish.publications.register("plugin") {
  version = project.version as String
  id = "mapsquared"
  channel = "Release"
  changelog = releaseNotes
  apiKey = providers.environmentVariable("HANGAR_UPLOAD_KEY")
  platforms.paper {
    jar = mapsquaredPlatform.productionJar
    platformVersions.add(minecraftVersion)
  }
}

publishMods.modrinth {
  minecraftVersions.add(minecraftVersion)
  modLoaders.addAll("paper", "folia")
}
