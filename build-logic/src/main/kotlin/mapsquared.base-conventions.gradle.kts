plugins {
  id("java-library")
  id("net.kyori.indra")
  id("net.kyori.indra.git")
}

group = rootProject.group
version = rootProject.version
description = rootProject.description

val javaTargetVersion = providers.gradleProperty("javaTargetVersion").map(String::toInt).getOrElse(25)

indra {
  javaVersions {
    minimumToolchain(javaTargetVersion)
    target(javaTargetVersion)
  }
}

repositories {
  mavenCentral {
    mavenContent { releasesOnly() }
  }
  maven("https://repo.jpenilla.xyz/snapshots/") {
    mavenContent {
      includeGroup("xyz.jpenilla")
      snapshotsOnly()
    }
  }
  maven("https://central.sonatype.com/repository/maven-snapshots/") {
    mavenContent { snapshotsOnly() }
  }
  maven("https://repo.papermc.io/repository/maven-public/")
  maven("https://cursemaven.com") {
    content {
      includeGroup("curse.maven")
    }
  }
}

tasks.withType(JavaCompile::class).configureEach {
  // We don't care about annotations being unclaimed by processors,
  // missing annotation (values), or Java serialization
  options.compilerArgs.add("-Xlint:-processing,-classfile,-serial")
}
