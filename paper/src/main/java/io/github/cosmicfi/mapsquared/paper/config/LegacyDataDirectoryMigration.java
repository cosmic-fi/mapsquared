package io.github.cosmicfi.mapsquared.paper.config;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public final class LegacyDataDirectoryMigration {
    private LegacyDataDirectoryMigration() {
    }

    public static Result migrate(final Path mapsquaredDirectory) throws IOException {
        final Path destination = mapsquaredDirectory.toAbsolutePath().normalize();
        final int[] copiedFiles = {0};
        final int[] skippedEntries = {0};
        boolean found = false;
        for (final String directoryName : new String[] {"mapsquared", "squaremap"}) {
            final Path source = destination.resolveSibling(directoryName);
            if (destination.equals(source)) {
                continue;
            }
            final BasicFileAttributes sourceAttributes;
            try {
                sourceAttributes = Files.readAttributes(source, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
            } catch (final NoSuchFileException ex) {
                continue;
            }
            if (!sourceAttributes.isDirectory()) {
                throw new IOException("Legacy plugin data path is not a directory: " + source);
            }
            found = true;
            Files.createDirectories(destination);
            Files.walkFileTree(source, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult preVisitDirectory(final Path directory, final BasicFileAttributes attributes) throws IOException {
                    final Path target = destination.resolve(source.relativize(directory));
                    if (Files.exists(target, LinkOption.NOFOLLOW_LINKS)) {
                        if (!Files.isDirectory(target, LinkOption.NOFOLLOW_LINKS)) {
                            skippedEntries[0]++;
                            return FileVisitResult.SKIP_SUBTREE;
                        }
                    } else {
                        Files.createDirectory(target);
                    }
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFile(final Path file, final BasicFileAttributes attributes) throws IOException {
                    if (!attributes.isRegularFile()) {
                        skippedEntries[0]++;
                        return FileVisitResult.CONTINUE;
                    }
                    final Path target = destination.resolve(source.relativize(file));
                    if (Files.exists(target, LinkOption.NOFOLLOW_LINKS)) {
                        skippedEntries[0]++;
                        return FileVisitResult.CONTINUE;
                    }
                    Files.copy(file, target, StandardCopyOption.COPY_ATTRIBUTES);
                    copiedFiles[0]++;
                    return FileVisitResult.CONTINUE;
                }
            });
        }
        return new Result(found, copiedFiles[0], skippedEntries[0]);
    }

    public record Result(boolean legacyDirectoryFound, int copiedFiles, int skippedEntries) {
    }
}
