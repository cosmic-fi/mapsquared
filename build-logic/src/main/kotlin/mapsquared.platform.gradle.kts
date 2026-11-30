import me.modmuss50.mpp.ReleaseType

plugins {
  id("mapsquared.base-conventions")
  id("com.gradleup.shadow")
  id("me.modmuss50.mod-publish-plugin")
}

val platformExt = extensions.create("mapsquaredPlatform", MapSquaredPlatformExtension::class)

decorateVersion()

tasks {
  jar {
    manifest {
      attributes(
        "mapsquared-version" to project.version,
        "mapsquared-commit" to lastCommitHash(),
        "mapsquared-branch" to currentBranch(),
      )
    }
  }
  shadowJar {
    mergeServiceFiles()
    // Needed for mergeServiceFiles to work properly in Shadow 9+
    filesMatching("META-INF/services/**") {
      duplicatesStrategy = DuplicatesStrategy.INCLUDE
    }

    from(rootProject.projectDir.resolve("LICENSE")) {
      rename("LICENSE", "META-INF/LICENSE_${rootProject.name}")
    }
    minimize {
      exclude { it.moduleName.contains("mapsquared") }
      exclude(dependency("io.undertow:.*:.*")) // does not like being minimized _or_ relocated (xnio errors)
    }
    dependencies {
      exclude(dependency("com.google.errorprone:.*:.*"))
    }
    listOf(
      "org.owasp.html",
      "org.owasp.shim",
      "org.spongepowered.configurate",
    ).forEach(::reloc)
  }
  val copyJar = register("copyJar", CopyFile::class) {
    fileToCopy = platformExt.productionJar
    destination = platformExt.productionJar.flatMap {
      rootProject.layout.buildDirectory.file("libs/${it.asFile.name}")
    }
  }
  assemble {
    dependsOn(copyJar)
  }
  javadoc {
    enabled = false
  }
}

val modrinthProjectId = providers.gradleProperty("modrinthProjectId")
  .orElse(providers.environmentVariable("MODRINTH_PROJECT_ID"))

publishMods.modrinth {
  projectId = modrinthProjectId.getOrElse("")
  type = ReleaseType.STABLE
  file = platformExt.productionJar
  changelog = releaseNotes
  accessToken = providers.environmentVariable("MODRINTH_TOKEN")
}

tasks.matching { it.name == "publishModrinth" }.configureEach {
  onlyIf("MODRINTH_PROJECT_ID or -PmodrinthProjectId must be configured") {
    modrinthProjectId.isPresent
  }
}
