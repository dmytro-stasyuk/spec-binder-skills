package com.example.library.support;

import org.picocontainer.Disposable;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

/**
 * A temporary folder for the files a scenario exports. It is created on first use, and PicoContainer
 * deletes it when the scenario ends, through {@link Disposable}.
 */
public class ExportFolder implements Disposable {

    private Path folder;

    public Path file(String name) throws IOException {
        if (folder == null) {
            folder = Files.createTempDirectory("library-export-");
        }
        return folder.resolve(name);
    }

    @Override
    public void dispose() {
        if (folder == null) {
            return;
        }
        try (Stream<Path> paths = Files.walk(folder)) {
            paths.sorted(Comparator.reverseOrder()).forEach(ExportFolder::delete);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void delete(Path path) {
        try {
            Files.delete(path);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
