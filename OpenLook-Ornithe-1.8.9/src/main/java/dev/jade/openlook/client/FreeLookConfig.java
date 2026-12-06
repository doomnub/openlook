package dev.jade.openlook.client;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

/** Fallback config: no Forge config classes or client-specific libraries are needed. */
public final class FreeLookConfig {
    private static final String FILE_NAME = "openlook.properties";

    public boolean enabled = true;
    public String activationMode = "SMART";
    public String perspective = "BACK";
    public int tapThresholdMs = 250;
    public double sensitivityMultiplier = 1.0D;
    public int pitchLimit = 90;
    /** LWJGL keyboard code; negative values -100..-1 represent mouse buttons 0..99. */
    public int keyCode = 56;

    private File file;

    public static FreeLookConfig load(File gameDirectory) {
        FreeLookConfig config = new FreeLookConfig();
        File configDirectory = new File(gameDirectory, "config");
        if (!configDirectory.exists() && !configDirectory.mkdirs()) {
            System.err.println("[OpenLook] Could not create config directory: " + configDirectory);
        }
        config.file = new File(configDirectory, FILE_NAME);
        if (config.file.isFile()) {
            Properties properties = new Properties();
            FileInputStream input = null;
            try {
                input = new FileInputStream(config.file);
                properties.load(input);
                config.read(properties);
            } catch (IOException exception) {
                System.err.println("[OpenLook] Could not read config; defaults will be used.");
                exception.printStackTrace();
            } finally {
                if (input != null) {
                    try { input.close(); } catch (IOException ignored) { }
                }
            }
        }
        config.save();
        return config;
    }

    private void read(Properties properties) {
        enabled = Boolean.parseBoolean(properties.getProperty("enabled", Boolean.toString(enabled)));
        activationMode = enumValue(properties.getProperty("activationMode", activationMode),
                new String[] {"SMART", "HOLD", "TOGGLE"}, "SMART");
        perspective = enumValue(properties.getProperty("perspective", perspective),
                new String[] {"BACK", "FRONT", "KEEP"}, "BACK");
        tapThresholdMs = clamp(parseInt(properties.getProperty("tapThresholdMs"), tapThresholdMs), 50, 1000);
        sensitivityMultiplier = clamp(parseDouble(properties.getProperty("sensitivityMultiplier"), sensitivityMultiplier), 0.1D, 4.0D);
        pitchLimit = clamp(parseInt(properties.getProperty("pitchLimit"), pitchLimit), 15, 90);
        keyCode = parseInt(properties.getProperty("keyCode"), keyCode);
        if (keyCode < -100 || keyCode > 255) keyCode = 56;
    }

    public void save() {
        if (file == null) return;
        Properties properties = new Properties();
        properties.setProperty("enabled", Boolean.toString(enabled));
        properties.setProperty("activationMode", activationMode);
        properties.setProperty("tapThresholdMs", Integer.toString(tapThresholdMs));
        properties.setProperty("perspective", perspective);
        properties.setProperty("sensitivityMultiplier", Double.toString(sensitivityMultiplier));
        properties.setProperty("pitchLimit", Integer.toString(pitchLimit));
        properties.setProperty("keyCode", Integer.toString(keyCode));
        FileOutputStream output = null;
        try {
            output = new FileOutputStream(file);
            properties.store(output, "OpenLook settings for OpenLook on Ornithe 1.8.9");
        } catch (IOException exception) {
            System.err.println("[OpenLook] Could not save config: " + file);
            exception.printStackTrace();
        } finally {
            if (output != null) {
                try { output.close(); } catch (IOException ignored) { }
            }
        }
    }

    private static int parseInt(String value, int fallback) {
        if (value == null) return fallback;
        try { return Integer.parseInt(value.trim()); }
        catch (NumberFormatException ignored) { return fallback; }
    }

    private static double parseDouble(String value, double fallback) {
        if (value == null) return fallback;
        try {
            double parsed = Double.parseDouble(value.trim());
            return Double.isNaN(parsed) || Double.isInfinite(parsed) ? fallback : parsed;
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static String enumValue(String value, String[] allowed, String fallback) {
        if (value != null) {
            for (String option : allowed) {
                if (option.equalsIgnoreCase(value.trim())) return option;
            }
        }
        return fallback;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
