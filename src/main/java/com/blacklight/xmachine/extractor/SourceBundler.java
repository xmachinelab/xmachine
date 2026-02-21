package com.blacklight.xmachine.extractor;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.stream.Stream;

public class SourceBundler {

    private static final Set<String> SKIP_DIRS = Set.of("target", "node_modules", ".git", ".idea", "build", ".settings", ".classpath", ".project");
    private static final Set<String> INCLUDE_EXTENSIONS = Set.of(".java", ".jsx", ".tsx", ".js", ".ts", ".json", ".css", ".html");

    public static void main(String[] args) {
        Path moduleRoot = Paths.get(".").toAbsolutePath().normalize();
        Path outputFile = Paths.get("module_dump_xmachine.txt");

        try (BufferedWriter writer = Files.newBufferedWriter(outputFile)) {
            try (Stream<Path> pathStream = Files.walk(moduleRoot)) {
                pathStream
                        .filter(Files::isRegularFile)
                        .filter(path -> !shouldSkip(path))
                        .filter(SourceBundler::isIncludeFile)
                        .forEach(path -> {
                            try {
                                String relativePath = moduleRoot.relativize(path).toString();
                                writer.write("\n" + "=".repeat(80) + "\n");
                                writer.write("FILE: " + relativePath + "\n");
                                writer.write("=".repeat(80) + "\n\n");

                                writer.write(Files.readString(path));
                                writer.write("\n\n");
                            } catch (IOException e) {
                                System.err.println("Error reading: " + path + " -> " + e.getMessage());
                            }
                        });
            }
            System.out.println("Success! File generated at: " + outputFile.toAbsolutePath());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static boolean shouldSkip(Path path) {
        // Check if any segment of the path is in our SKIP_DIRS set
        for (Path segment : path) {
            if (SKIP_DIRS.contains(segment.toString())) {
                return true;
            }
        }
        return false;
    }

    private static boolean isIncludeFile(Path path) {
        String filename = path.getFileName().toString().toLowerCase();
        return INCLUDE_EXTENSIONS.stream().anyMatch(filename::endsWith);
    }
}