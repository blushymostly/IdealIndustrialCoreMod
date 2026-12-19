package ru.iis.core;

import java.io.*;
import java.util.Properties;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;

public final class Settings {
    private final Path config;
    public Settings(Path config) { this.config = config; }

    public String version(boolean client) {
        String value = read("idealindustrialcore/version.txt");
        return value.isEmpty() && client ? read("txloader/load/iis/version.txt") : value;
    }

    private String read(String path) {
        try {
            String version = new String(Files.readAllBytes(config.resolve(path)), StandardCharsets.UTF_8).trim();
            return version.matches("[A-Za-z0-9][A-Za-z0-9._+-]{0,63}") ? version : "";
        } catch (IOException ignored) { return ""; }
    }

    public Properties load(boolean client) {
        Properties p = new Properties();
        if (client) {
            p.setProperty("confirmExit","false");
            p.setProperty("windowTitle","true");
            p.setProperty("windowIcon","true");
        } else p.setProperty("welcome","true");
        Path file = config.resolve("idealindustrialcore").resolve(client ? "client.cfg" : "server.cfg");
        try {
            if (Files.exists(file)) {
                try (Reader r = Files.newBufferedReader(file)) { p.load(r); }
            } else {
                Files.createDirectories(file.getParent());
                try (Writer w = Files.newBufferedWriter(file, StandardOpenOption.CREATE_NEW)) {
                    p.store(w, "IdealIndustrialCoreMod - true / false");
                }
            }
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("[IdealIndustrialCore] " + file + ": " + e);
        }
        return p;
    }
}
