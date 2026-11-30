package io.github.cosmicfi.mapsquared.paper.config;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyDataDirectoryMigrationTest {
    @TempDir
    Path serverDirectory;

    @Test
    void copiesLegacyFilesAndKeepsOriginals() throws Exception {
        final Path legacy = this.serverDirectory.resolve("plugins/squaremap");
        final Path oldConfig = legacy.resolve("config.yml");
        final Path oldTiles = legacy.resolve("web/tiles/world/0/0.png");
        Files.createDirectories(oldTiles.getParent());
        Files.writeString(oldConfig, "old config");
        Files.writeString(oldTiles, "tile");

        final LegacyDataDirectoryMigration.Result result =
            LegacyDataDirectoryMigration.migrate(this.serverDirectory.resolve("plugins/MapSquared"));

        assertTrue(result.legacyDirectoryFound());
        assertEquals(2, result.copiedFiles());
        assertEquals(0, result.skippedEntries());
        assertEquals("old config", Files.readString(this.serverDirectory.resolve("plugins/MapSquared/config.yml")));
        assertEquals("tile", Files.readString(this.serverDirectory.resolve("plugins/MapSquared/web/tiles/world/0/0.png")));
        assertEquals("old config", Files.readString(oldConfig));
        assertEquals("tile", Files.readString(oldTiles));
    }

    @Test
    void existingMapSquaredFilesTakePrecedence() throws Exception {
        final Path legacy = this.serverDirectory.resolve("plugins/squaremap");
        final Path destination = this.serverDirectory.resolve("plugins/MapSquared");
        Files.createDirectories(legacy);
        Files.createDirectories(destination);
        Files.writeString(legacy.resolve("config.yml"), "old config");
        Files.writeString(destination.resolve("config.yml"), "new config");

        final LegacyDataDirectoryMigration.Result result = LegacyDataDirectoryMigration.migrate(destination);

        assertEquals(0, result.copiedFiles());
        assertEquals(1, result.skippedEntries());
        assertEquals("new config", Files.readString(destination.resolve("config.yml")));
        assertEquals("old config", Files.readString(legacy.resolve("config.yml")));
    }

    @Test
    void doesNothingWhenThereIsNoLegacyDirectory() throws Exception {
        final Path destination = this.serverDirectory.resolve("plugins/MapSquared");

        final LegacyDataDirectoryMigration.Result result = LegacyDataDirectoryMigration.migrate(destination);

        assertFalse(result.legacyDirectoryFound());
        assertEquals(0, result.copiedFiles());
        assertEquals(0, result.skippedEntries());
        assertFalse(Files.exists(destination));
    }

    @Test
    void copiesPreviousLowercaseMapSquaredDirectoryWhenCaseSensitive() throws Exception {
        final Path legacy = this.serverDirectory.resolve("plugins/mapsquared");
        final Path destination = this.serverDirectory.resolve("plugins/MapSquared");
        assumeFalse(legacy.equals(destination));
        Files.createDirectories(legacy);
        Files.writeString(legacy.resolve("config.yml"), "old config");

        final LegacyDataDirectoryMigration.Result result = LegacyDataDirectoryMigration.migrate(destination);

        assertTrue(result.legacyDirectoryFound());
        assertEquals(1, result.copiedFiles());
        assertEquals("old config", Files.readString(destination.resolve("config.yml")));
        assertEquals("old config", Files.readString(legacy.resolve("config.yml")));
    }
}
