package com.minecolonies.core.generation;

import org.jetbrains.annotations.NotNull;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Meadowmark 26.1: some providers read the project's own src/main/resources. They used to find it relative to the
 * output folder or to ldtteam's run folder; this finds it from the working directory instead, so the generators can
 * write anywhere (see the clientData/serverData runs in build.gradle).
 */
public final class DatagenPaths
{
    private DatagenPaths()
    {
    }

    /**
     * @return the project's src/main/resources folder: the first parent of the working directory that has one.
     */
    @NotNull
    public static Path mainResources()
    {
        for (Path dir = Path.of("").toAbsolutePath(); dir != null; dir = dir.getParent())
        {
            final Path resources = dir.resolve("src").resolve("main").resolve("resources");
            if (Files.isDirectory(resources.resolve("assets").resolve("minecolonies")))
            {
                return resources;
            }
        }
        throw new IllegalStateException("src/main/resources not found above " + Path.of("").toAbsolutePath());
    }
}
