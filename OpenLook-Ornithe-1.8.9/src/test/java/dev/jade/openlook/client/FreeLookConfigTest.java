package dev.jade.openlook.client;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

/** Standalone config-file tests; no Minecraft workspace is required. */
public final class FreeLookConfigTest {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) throws IOException {
        File directory = new File(System.getProperty("java.io.tmpdir"),
                "standalone-freelook-config-test-" + System.nanoTime());
        File configDirectory = new File(directory, "config");
        check(configDirectory.mkdirs(), "create temp config directory");
        File file = new File(configDirectory, "openlook.properties");

        Properties values = new Properties();
        values.setProperty("enabled", "false");
        values.setProperty("activationMode", "toggle");
        values.setProperty("tapThresholdMs", "5000");
        values.setProperty("perspective", "front");
        values.setProperty("sensitivityMultiplier", "0.05");
        values.setProperty("pitchLimit", "120");
        values.setProperty("keyCode", "-99");
        FileOutputStream output = new FileOutputStream(file);
        try { values.store(output, "test"); } finally { output.close(); }

        FreeLookConfig config = FreeLookConfig.load(directory);
        check(!config.enabled, "enabled option");
        check("TOGGLE".equals(config.activationMode), "case-insensitive mode");
        check(config.tapThresholdMs == 1000, "threshold clamp");
        check("FRONT".equals(config.perspective), "case-insensitive perspective");
        check(Math.abs(config.sensitivityMultiplier - 0.1D) < 0.000001D, "sensitivity clamp");
        check(config.pitchLimit == 90, "pitch clamp");
        check(config.keyCode == -99, "mouse-button key code");

        deleteTree(directory);
        System.out.println("PASS: config parsing, validation, clamping, and mouse binding");
    }

    private static void deleteTree(File file) {
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) deleteTree(child);
        }
        if (file.exists() && !file.delete()) {
            throw new AssertionError("Could not delete temporary file " + file);
        }
    }
}
