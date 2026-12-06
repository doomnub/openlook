package dev.jade.openlook.client;

import org.polyfrost.oneconfig.api.config.v1.Config;
import org.polyfrost.oneconfig.api.config.v1.Property;
import org.polyfrost.oneconfig.api.config.v1.Tree;
import org.polyfrost.oneconfig.api.config.v1.TreeBuilders;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;

/** Native OneConfig v1 settings card. Loaded only through OneConfig's own entrypoint. */
public final class OpenLookOneConfig extends Config {
    public static volatile OpenLookOneConfig INSTANCE;

    public OpenLookOneConfig() {
        super("openlook", "OpenLook", Config.Category.VISUALS);
        INSTANCE = this;
    }

    @Override
    protected Tree makeTree() {
        Tree tree = Tree.tree("openlook");
        addSwitch(tree, "enabled", "Enable OpenLook", true,
                "Master switch for freelook.", "General", null);
        TreeBuilders.dropdown(tree, "activationMode", "Activation Mode", 0,
                Arrays.asList("SMART", "HOLD", "TOGGLE"), Collections.<String, String>emptyMap(),
                "SMART taps to toggle and holds momentarily; HOLD and TOGGLE behave as named.", "General", null);
        TreeBuilders.dropdown(tree, "perspective", "Perspective", 0,
                Arrays.asList("BACK", "FRONT", "KEEP"), Collections.<String, String>emptyMap(),
                "Camera perspective while freelook is active.", "Camera", null);
        TreeBuilders.slider(tree, "tapThresholdMs", "Tap Threshold", 250.0F,
                50.0F, 1000.0F, 25.0F, "ms", "SMART mode tap/hold threshold.", "General", null);
        TreeBuilders.slider(tree, "sensitivityMultiplier", "Camera Sensitivity", 1.0F,
                0.1F, 4.0F, 0.1F, "x", "Sensitivity multiplier for freelook camera movement.", "Camera", null);
        TreeBuilders.slider(tree, "pitchLimit", "Pitch Limit", 90.0F,
                15.0F, 90.0F, 1.0F, "°", "Maximum camera pitch in either direction.", "Camera", null);
        return tree;
    }

    /** Java cannot spell a call to Kotlin's generated method named "switch" because it is a keyword. */
    private static void addSwitch(Tree tree, String id, String title, boolean value,
                                  String description, String category, String subcategory) {
        try {
            Method method = TreeBuilders.class.getMethod("switch", Tree.class, String.class,
                    String.class, boolean.class, String.class, String.class, String.class);
            method.invoke(null, tree, id, title, Boolean.valueOf(value), description, category, subcategory);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not create OpenLook's OneConfig switch option", exception);
        }
    }

    public void apply(FreeLookConfig target) {
        Tree tree = getTree();
        if (tree == null) return;
        target.enabled = value(tree, "enabled", Boolean.class, target.enabled).booleanValue();
        int mode = value(tree, "activationMode", Integer.class, Integer.valueOf(0)).intValue();
        int view = value(tree, "perspective", Integer.class, Integer.valueOf(0)).intValue();
        target.activationMode = mode == 1 ? "HOLD" : mode == 2 ? "TOGGLE" : "SMART";
        target.perspective = view == 1 ? "FRONT" : view == 2 ? "KEEP" : "BACK";
        target.tapThresholdMs = clamp(value(tree, "tapThresholdMs", Float.class, Float.valueOf(250.0F)).intValue(), 50, 1000);
        target.sensitivityMultiplier = clamp(value(tree, "sensitivityMultiplier", Float.class, Float.valueOf(1.0F)).doubleValue(), 0.1D, 4.0D);
        target.pitchLimit = clamp(value(tree, "pitchLimit", Float.class, Float.valueOf(90.0F)).intValue(), 15, 90);
    }

    private static <T> T value(Tree tree, String id, Class<T> type, T fallback) {
        Property<?> property = tree.getProp(id);
        if (property == null) return fallback;
        Object value = property.get();
        return type.isInstance(value) ? type.cast(value) : fallback;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
