plugins {
  id("mapsquared.base-conventions")
  id("net.neoforged.moddev")
}

val minecraftVersion = providers.gradleProperty("minecraftVersion").orElse(libs.versions.minecraft).get()
val biomeResolverCompat = when {
  minecraftVersion.startsWith("26.1.") -> "26.1"
  minecraftVersion.startsWith("26.2") -> "26.2"
  minecraftVersion.startsWith("26.3") -> "26.3"
  else -> error("Unsupported Minecraft version: $minecraftVersion")
}

sourceSets.main {
  java.srcDir("src/compat/$biomeResolverCompat/java")
}

// ModDev supplies Mojang-mapped Minecraft classes for shared code; this is not a NeoForge runtime module.
neoForge {
  enable {
    neoFormVersion = providers.gradleProperty("neoformVersion").orElse(libs.versions.neoform).get()
  }
  accessTransformers.from(layout.projectDirectory.file("src/main/resources/mapsquared-common-at.cfg"))
  addModdingDependenciesTo(sourceSets.test.get())
}

dependencies {
  api(projects.mapsquaredApi)
  api("com.google.inject:guice:${libs.versions.guice.get()}:classes") {
    exclude("com.google.guava") // provided by minecraft
  }
  api(libs.guiceAssistedInject) {
    exclude("com.google.guava") // provided by minecraft
  }

  api(platform(libs.adventureBom))
  compileOnlyApi(libs.adventureApi)
  compileOnlyApi(libs.adventureTextSerializerPlain)
  compileOnly(libs.adventureTextSerializerGson)
  compileOnlyApi(libs.miniMessage)

  api(platform(libs.cloudBom))
  api(platform(libs.cloudMinecraftBom))
  api(platform(libs.cloudProcessorsBom))
  api(libs.cloudCore)
  api(libs.cloudConfirmation)
  compileOnly(libs.cloudBrigadier)
  api(libs.cloudMinecraftExtras)

  api(platform(libs.configurateBom))
  api(libs.configurateYaml) {
    // Provided by the adventure platform
    exclude("net.kyori", "option")
  }

  api(libs.undertow)

  api(libs.htmlSanitizer) {
    isTransitive = false // depends on guava, provided by mc at runtime
  }
  api(libs.htmlSanitizerJ8) {
    isTransitive = false // depends on guava, provided by mc at runtime
  }
  api(libs.htmlSanitizerJ10) {
    isTransitive = false // depends on guava, provided by mc at runtime
  }

  compileOnly("curse.maven:moonrise-1096335:8986192")

  testImplementation(platform(libs.junitBom))
  testImplementation(libs.junitJupiter)
  testRuntimeOnly(libs.junitLauncher)
  testRuntimeOnly(libs.adventureApi)
  testRuntimeOnly(libs.miniMessage)
}

@UntrackedTask(because = "Up-to-date checking for this needs further thought")
abstract class BuildFrontend : DefaultTask() {
  @get:OutputDirectory
  abstract val outputDir: DirectoryProperty

  @get:Internal
  abstract val workingDir: DirectoryProperty

  @get:Input
  abstract val command: ListProperty<String>

  @get:Inject
  abstract val exec: ExecOperations

  @TaskAction
  fun run() {
    outputDir.get().asFile.deleteRecursively()
    outputDir.get().asFile.mkdirs()
    exec.exec {
      commandLine(command.get())
      workingDir(this@BuildFrontend.workingDir.asFile)
    }
  }
}

val buildFrontend = tasks.register<BuildFrontend>("buildFrontend") {
  outputDir = layout.buildDirectory.dir("web")
  workingDir = layout.settingsDirectory.dir("web")
  val isWindows = System.getProperty("os.name").lowercase().contains("win")
  command = if (isWindows) {
    // Not sure if this will always work, Windows users can complain if it doesn't
    listOf("bun", "run", "build")
  } else {
    listOf("bash", "-c", "bun run build")
  }
}

tasks.processResources {
  from(buildFrontend.flatMap { it.outputDir }) {
    into("web")
    exclude("tiles/**")
  }
}
