package com.mrcrayfish.guns;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests run with the server side of Minecraft only, so a client reference in main fails here
 * the same way it would on a dedicated server.
 */
class ClientOnlyTest
{
    private static final Path MAIN_CLASSES = Path.of("build/classes/java/main");

    @BeforeAll
    static void bootstrap()
    {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void clientClassesAreAbsentOnTheServer()
    {
        assertEquals(EnvType.SERVER, FabricLoader.getInstance().getEnvironmentType());
        assertThrows(ClassNotFoundException.class, () -> Class.forName("net.minecraft.client.Minecraft"));
        assertThrows(ClassNotFoundException.class, () -> Class.forName("com.mrcrayfish.guns.CgmFabricClient"));
    }

    @Test
    void everyMainClassLinksOnTheServer() throws Exception
    {
        List<Path> classes = mainClasses();
        assertTrue(classes.size() > 50, "main classes not found");
        for(Path path : classes)
        {
            String bytecode = new String(Files.readAllBytes(path), StandardCharsets.ISO_8859_1);
            assertFalse(bytecode.contains("net/minecraft/client/"), path + " references a client class");

            String name = MAIN_CLASSES.relativize(path).toString().replaceAll("[/\\\\]", ".").replaceAll("\\.class$", "");
            if(!name.contains(".guns.mixin.")) // Mixin classes cannot be loaded directly
            {
                Class<?> type = Class.forName(name, false, getClass().getClassLoader());
                type.getDeclaredMethods();
                type.getDeclaredFields();
            }
        }
    }

    @Test
    void clientMixinsAreOnlyInTheClientConfig() throws IOException
    {
        assertFalse(Files.readString(Path.of("src/main/resources/cgm.mixins.json")).contains("client."));
        String mod = Files.readString(Path.of("src/main/resources/fabric.mod.json")).replaceAll("\\s", "");
        assertTrue(mod.contains("{\"config\":\"cgm.client.mixins.json\",\"environment\":\"client\"}"));
    }

    private static List<Path> mainClasses() throws IOException
    {
        try(Stream<Path> files = Files.walk(MAIN_CLASSES))
        {
            return files.filter(path -> path.toString().endsWith(".class")).toList();
        }
    }
}
