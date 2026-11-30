import org.gradle.api.file.RegularFileProperty
import javax.inject.Inject

abstract class MapSquaredPlatformExtension @Inject constructor() {
  abstract val productionJar: RegularFileProperty
}
