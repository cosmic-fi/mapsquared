package io.github.cosmicfi.mapsquared.common.updatechecker;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.jar.Manifest;
import net.minecraft.SharedConstants;
import org.apache.logging.log4j.Logger;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.github.cosmicfi.mapsquared.common.config.Messages;
import io.github.cosmicfi.mapsquared.common.util.MapSquaredJarAccess;

@DefaultQualifier(NonNull.class)
public record UpdateChecker(Logger logger) {
    private static final String GITHUB_REPO = "cosmic-fi/mapsquared";
    private static final String MODRINTH_PROJECT = "mapsquared";
    static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(10);
    static final int MAX_RESPONSE_SIZE = 2 * 1024 * 1024;
    static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
        .connectTimeout(REQUEST_TIMEOUT)
        .followRedirects(HttpClient.Redirect.NORMAL)
        .build();

    public void checkVersion() {
        this.logger.info(Messages.UPDATE_CHECKER_FETCHING_VERSION_INFORMATION);

        final @Nullable Manifest manifest = MapSquaredJarAccess.manifest(UpdateChecker.class); // we expect to be shaded into platform jars
        if (manifest == null) {
            this.logger.warn("Failed to locate manifest, cannot check for updates.");
            return;
        }

        final String currentVersion = manifest.getMainAttributes().getValue("mapsquared-version");
        if (currentVersion.contains("-SNAPSHOT")) {
            new GitHubSnapshotUpdateChecker(
                this.logger,
                GITHUB_REPO,
                currentVersion,
                manifest.getMainAttributes().getValue("mapsquared-commit"),
                manifest.getMainAttributes().getValue("mapsquared-branch")
            ).checkVersion();
        } else {
            new ModrinthUpdateChecker(
                this.logger,
                MODRINTH_PROJECT,
                currentVersion,
                SharedConstants.getCurrentVersion().name()
            ).checkVersion();
        }
    }

    static String userAgent(final String currentVersion) {
        return "mapsquared/%s (https://github.com/cosmic-fi/mapsquared)".formatted(currentVersion);
    }
}
