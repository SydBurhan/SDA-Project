package com.trimanagepro.service;

import java.io.*;
import java.util.Properties;

public class SettingsManager {

    private static final String FILE = "user_settings.properties";

    public static Properties load() {
        Properties p = new Properties();

        File f = new File(FILE);
        if (!f.exists()) {
            return defaultSettings();
        }

        try (FileInputStream fis = new FileInputStream(f)) {
            p.load(fis);
        } catch (Exception e) {
            e.printStackTrace();
            return defaultSettings();
        }

        return p;
    }

    public static void save(Properties p) {
        try (FileOutputStream fos = new FileOutputStream(FILE)) {
            p.store(fos, "User Settings");
        } catch (Exception e) {
            throw new RuntimeException("Failed to save settings");
        }
    }

    public static Properties defaultSettings() {
        Properties p = new Properties();
        p.setProperty("theme", "Dark");  // Dark theme as default
        p.setProperty("notifications", "true");
        p.setProperty("fontSize", "14");
        return p;
    }
}
