plugins {
  id("mapsquared.parent")
  // Loaded once so the Paper and demo projects share run-paper's build services
  alias(libs.plugins.run.paper) apply false
}
