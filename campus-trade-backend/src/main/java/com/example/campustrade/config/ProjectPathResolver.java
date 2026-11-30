package com.example.campustrade.config;

import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
public class ProjectPathResolver {

    public Path resolveProjectRoot() {
        Path current = Paths.get("").toAbsolutePath().normalize();
        Path cursor = current;
        while (cursor != null) {
            if (isWorkspaceRoot(cursor)) {
                return cursor;
            }
            if (isBackendModule(cursor) && cursor.getParent() != null) {
                return cursor.getParent().normalize();
            }
            cursor = cursor.getParent();
        }
        return current;
    }

    public Path resolveWithinProject(String relativePath) {
        return resolveProjectRoot().resolve(relativePath).normalize();
    }

    private boolean isWorkspaceRoot(Path path) {
        return Files.exists(path.resolve("AGENTS.md"))
                && Files.exists(path.resolve("campus-trade-backend"));
    }

    private boolean isBackendModule(Path path) {
        Path fileName = path.getFileName();
        return fileName != null
                && "campus-trade-backend".equals(fileName.toString())
                && Files.exists(path.resolve("pom.xml"));
    }
}
