package com.dseel.imageframe.build;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Map;
import java.util.TreeMap;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;

public final class UniversalJar {
    private static final String MOD_PACKAGE = "com/dseel/imageframe/";
    private static final String FABRIC_PACKAGE = "com/dseel/imageframe/fabric/";
    private static final String MANIFEST = JarFile.MANIFEST_NAME;
    private static final LocalDateTime ENTRY_TIME = LocalDateTime.of(1980, 1, 1, 0, 0);

    private static final Remapper FABRIC_RELOCATOR = new Remapper(Opcodes.ASM9) {
        @Override
        public String map(String name) {
            return name.startsWith(MOD_PACKAGE) ? FABRIC_PACKAGE + name.substring(MOD_PACKAGE.length()) : name;
        }

        @Override
        public Object mapValue(Object value) {
            return value instanceof String text ? relocateNames(text) : super.mapValue(value);
        }
    };

    private UniversalJar() {}

    public static void main(String[] args) throws IOException {
        if (args.length != 3) {
            throw new IllegalArgumentException("Expected NeoForge JAR, Fabric JAR, and output JAR");
        }

        Path output = Path.of(args[2]).toAbsolutePath();

        try (var neoForge = new JarFile(args[0]); var fabric = new JarFile(args[1])) {
            Manifest manifest = neoForge.getManifest();
            if (manifest == null) {
                manifest = new Manifest();
            }
            manifest.getMainAttributes().putIfAbsent(Attributes.Name.MANIFEST_VERSION, "1.0");
            Manifest fabricManifest = fabric.getManifest();
            if (fabricManifest != null) {
                for (var attribute : fabricManifest.getMainAttributes().entrySet()) {
                    if (attribute.getKey().toString().startsWith("Fabric-")) {
                        manifest.getMainAttributes().put(attribute.getKey(), relocateNames(attribute.getValue().toString()));
                    }
                }
            }

            Map<String, byte[]> entries = new TreeMap<>();
            collect(neoForge, false, entries);
            collect(fabric, true, entries);

            writeArchive(output, manifest, entries);
        }
    }

    private static void writeArchive(Path output, Manifest manifest, Map<String, byte[]> entries) throws IOException {
        Files.createDirectories(output.getParent());
        Path temporary = Files.createTempFile(output.getParent(), "imageframe-universal-", ".tmp");
        try {
            try (var archive = new JarOutputStream(Files.newOutputStream(temporary))) {
                archive.putNextEntry(newEntry(MANIFEST));
                manifest.write(archive);
                archive.closeEntry();
                for (var entry : entries.entrySet()) {
                    archive.putNextEntry(newEntry(entry.getKey()));
                    archive.write(entry.getValue());
                    archive.closeEntry();
                }
            }
            Files.move(temporary, output, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static void collect(JarFile source, boolean relocate, Map<String, byte[]> entries) throws IOException {
        var files = source.entries();
        while (files.hasMoreElements()) {
            JarEntry entry = files.nextElement();
            String name = entry.getName();
            if (entry.isDirectory() || name.equalsIgnoreCase(MANIFEST)) {
                continue;
            }

            byte[] data;
            try (var input = source.getInputStream(entry)) {
                data = input.readAllBytes();
            }

            if (relocate && name.endsWith(".class")) {
                ClassReader reader = new ClassReader(data);
                ClassWriter writer = new ClassWriter(0);
                reader.accept(new ClassRemapper(writer, FABRIC_RELOCATOR), 0);
                data = writer.toByteArray();
                name = FABRIC_RELOCATOR.map(reader.getClassName()) + ".class";
            } else if (relocate && (name.equals("fabric.mod.json")
                    || name.equals("imageframe.fabric.mixins.json") || name.endsWith(".refmap.json"))) {
                data = relocateNames(new String(data, StandardCharsets.UTF_8)).getBytes(StandardCharsets.UTF_8);
            }

            byte[] previous = entries.putIfAbsent(name, data);
            if (previous != null && !Arrays.equals(previous, data)) {
                throw new IOException("Loader JARs contain different copies of " + name);
            }
        }
    }

    private static String relocateNames(String text) {
        return text.replace(MOD_PACKAGE, FABRIC_PACKAGE)
                .replace("com.dseel.imageframe.", "com.dseel.imageframe.fabric.");
    }

    private static JarEntry newEntry(String name) {
        JarEntry entry = new JarEntry(name);
        entry.setTimeLocal(ENTRY_TIME);
        return entry;
    }
}
