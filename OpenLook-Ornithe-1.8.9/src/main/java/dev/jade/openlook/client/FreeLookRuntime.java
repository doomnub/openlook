package dev.jade.openlook.client;

import java.lang.reflect.Field;

/** Client-only freelook state. The player's real rotation is never sent to the server. */
public final class FreeLookRuntime {
    private static FreeLookRuntime instance;

    private final Gesture gesture = new Gesture();
    private Object minecraft;
    private FreeLookConfig config;
    private boolean initialized;

    private boolean active;
    private Object savedPlayer;
    private Object savedWorld;
    private Object settings;
    private int savedPerspective;
    private int requestedPerspective;
    private float cameraYaw;
    private float cameraPitch;

    private boolean cameraPatched;
    private Object patchedEntity;
    private Field yawField;
    private Field previousYawField;
    private Field pitchField;
    private Field previousPitchField;
    private float originalYaw;
    private float originalPreviousYaw;
    private float originalPitch;
    private float originalPreviousPitch;

    private FreeLookRuntime() { }

    public static void initialize() {
        instance = new FreeLookRuntime();
        instance.ensureInitialized(null);
    }

    public static FreeLookRuntime get() {
        if (instance == null) instance = new FreeLookRuntime();
        return instance;
    }

    private boolean ensureInitialized(Object renderer) {
        if (initialized) return minecraft != null && config != null;
        minecraft = Reflect.minecraft();
        if (minecraft == null && renderer != null) {
            minecraft = Reflect.field(renderer, "client", "minecraft", "mc", "field_78531_r");
        }
        if (minecraft == null) return false;
        config = FreeLookConfig.load(Reflect.gameDirectory(minecraft).file);
        initialized = true;
        System.out.println("[OpenLook] Initialized for Ornithe 1.8.9 (default key: Left Alt).");
        return true;
    }

    /** Called before vanilla polls mouse movement and before camera transforms. */
    public void tick(Object renderer) {
        if (!ensureInitialized(renderer)) return;
        restoreCameraFields();
        Object player = Reflect.field(minecraft, "player", "thePlayer", "field_71439_g");
        Object world = Reflect.field(minecraft, "world", "theWorld", "field_71441_e");
        Object screen = Reflect.field(minecraft, "currentScreen", "field_71462_r");
        Object gameSettings = Reflect.field(minecraft, "gameSettings", "options", "gameOptions", "field_71474_y");
        Object renderEntity = Reflect.invoke(minecraft, "getCameraEntity", "getRenderViewEntity", "func_175606_aa");
        boolean hasGameFocus = Reflect.booleanField(minecraft, true, "inGameHasFocus", "hasInGameFocus",
                "hasGameFocus", "focused", "hasFocus", "field_71415_G")
                && Reflect.invokeBoolean(minecraft, true, "isFocused", "hasGameFocus");
        boolean sleeping = Reflect.invokeBoolean(player, false, "isPlayerSleeping", "isSleeping", "func_70608_bn");
        boolean usable = config.enabled && player != null && world != null && screen == null
                && hasGameFocus && Reflect.isDisplayActive() && renderEntity == player && !sleeping;

        if (active && (player != savedPlayer || world != savedWorld)) {
            stop();
            gesture.reset();
            usable = false;
        }

        if (net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("oneconfig")) {
            OpenLookOneConfig oneConfig = OpenLookOneConfig.INSTANCE;
            if (oneConfig != null) {
                try { oneConfig.apply(config); }
                catch (Throwable ignored) { }
            }
        }

        boolean held = Reflect.isKeyDown(config.keyCode);
        boolean wanted = gesture.update(held, usable, config.activationMode,
                config.tapThresholdMs, System.nanoTime());
        if (active && !wanted) stop();
        if (!active && wanted) start(player, world, gameSettings);

        if (active && gameSettings != null) {
            Reflect.set(gameSettings, Integer.valueOf(requestedPerspective),
                    "thirdPersonView", "perspective", "field_74320_O");
        }
    }

    private void start(Object player, Object world, Object gameSettings) {
        if (player == null || world == null || gameSettings == null) return;
        Integer perspective = perspectiveValue(gameSettings);
        Float yaw = readFloat(player, "rotationYaw", "yaw", "field_70177_z");
        Float pitch = readFloat(player, "rotationPitch", "pitch", "field_70125_A");
        if (perspective == null || yaw == null || pitch == null) {
            System.err.println("[OpenLook] Required player or camera fields were not found; freelook was not activated.");
            return;
        }
        savedPlayer = player;
        savedWorld = world;
        settings = gameSettings;
        savedPerspective = perspective.intValue();
        requestedPerspective = "FRONT".equals(config.perspective) ? 2
                : "KEEP".equals(config.perspective) ? savedPerspective : 1;
        cameraYaw = yaw.floatValue();
        cameraPitch = pitch.floatValue();
        active = true;
        Reflect.set(settings, Integer.valueOf(requestedPerspective), "thirdPersonView", "perspective", "field_74320_O");
    }

    private void stop() {
        restoreCameraFields();
        if (!active) return;
        if (settings != null) {
            Reflect.set(settings, Integer.valueOf(savedPerspective), "thirdPersonView", "perspective", "field_74320_O");
        }
        active = false;
        savedPlayer = null;
        savedWorld = null;
        settings = null;
    }

    public void reset() {
        stop();
        gesture.reset();
    }

    /** Returns true when the vanilla Entity.turn call should be cancelled. */
    public boolean consumeTurn(Object entity, float mouseYaw, float mousePitch) {
        if (!initialized || !active || entity != savedPlayer) return false;
        float multiplier = (float) config.sensitivityMultiplier;
        cameraYaw += mouseYaw * 0.15F * multiplier;
        cameraPitch = clamp(cameraPitch - mousePitch * 0.15F * multiplier,
                -config.pitchLimit, config.pitchLimit);
        return true;
    }

    /** Temporarily substitutes camera angles while vanilla calculates the camera matrix/collision. */
    public void beginCamera(Object renderer) {
        if (!ensureInitialized(renderer) || !active || cameraPatched || savedPlayer == null) return;
        yawField = findField(savedPlayer, "rotationYaw", "yaw", "field_70177_z");
        previousYawField = findField(savedPlayer, "prevRotationYaw", "prevYaw", "previousYaw", "field_70126_B");
        pitchField = findField(savedPlayer, "rotationPitch", "pitch", "field_70125_A");
        previousPitchField = findField(savedPlayer, "prevRotationPitch", "prevPitch", "previousPitch", "field_70127_C");
        if (yawField == null || previousYawField == null || pitchField == null || previousPitchField == null) {
            clearPatchFields();
            return;
        }
        try {
            originalYaw = yawField.getFloat(savedPlayer);
            originalPreviousYaw = previousYawField.getFloat(savedPlayer);
            originalPitch = pitchField.getFloat(savedPlayer);
            originalPreviousPitch = previousPitchField.getFloat(savedPlayer);
            patchedEntity = savedPlayer;
            cameraPatched = true;
            yawField.setFloat(savedPlayer, cameraYaw);
            previousYawField.setFloat(savedPlayer, cameraYaw);
            pitchField.setFloat(savedPlayer, cameraPitch);
            previousPitchField.setFloat(savedPlayer, cameraPitch);
        } catch (Throwable exception) {
            restoreCameraFields();
        }
    }

    public void endCamera() {
        restoreCameraFields();
    }

    private void restoreCameraFields() {
        if (!cameraPatched || patchedEntity == null) {
            clearPatchFields();
            return;
        }
        try {
            yawField.setFloat(patchedEntity, originalYaw);
            previousYawField.setFloat(patchedEntity, originalPreviousYaw);
            pitchField.setFloat(patchedEntity, originalPitch);
            previousPitchField.setFloat(patchedEntity, originalPreviousPitch);
        } catch (Throwable exception) {
            System.err.println("[OpenLook] Failed to restore player rotation fields.");
            exception.printStackTrace();
        } finally {
            cameraPatched = false;
            patchedEntity = null;
            clearPatchFields();
        }
    }

    private void clearPatchFields() {
        yawField = null;
        previousYawField = null;
        pitchField = null;
        previousPitchField = null;
    }

    public boolean isActive() {
        return initialized && active;
    }

    private static Integer perspectiveValue(Object settings) {
        Field field = findField(settings, "thirdPersonView", "perspective", "field_74320_O");
        if (field == null) return null;
        try { return Integer.valueOf(field.getInt(settings)); }
        catch (Throwable ignored) { return null; }
    }

    private static Float readFloat(Object owner, String... names) {
        Field field = findField(owner, names);
        if (field == null) return null;
        try { return Float.valueOf(field.getFloat(owner)); }
        catch (Throwable ignored) { return null; }
    }

    private static Field findField(Object owner, String... names) {
        if (owner == null) return null;
        for (Class<?> type = owner.getClass(); type != null; type = type.getSuperclass()) {
            for (String name : names) {
                try {
                    Field field = type.getDeclaredField(name);
                    field.setAccessible(true);
                    return field;
                } catch (Throwable ignored) { }
            }
        }
        return null;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
