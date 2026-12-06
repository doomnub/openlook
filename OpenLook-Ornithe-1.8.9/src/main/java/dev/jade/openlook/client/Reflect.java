package dev.jade.openlook.client;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/** Small, fail-closed reflection bridge to keep game field names out of the runtime logic. */
final class Reflect {
    private Reflect() { }

    static Object minecraft() {
        String[] classes = {"net.minecraft.client.MinecraftClient", "net.minecraft.client.Minecraft"};
        String[] methods = {"getInstance", "getMinecraft", "func_71410_x"};
        for (String className : classes) {
            try {
                Class<?> type = Class.forName(className);
                Object instance = invokeStatic(type, methods);
                if (instance != null) return instance;
            } catch (Throwable ignored) { }
        }
        return null;
    }

    static Object field(Object owner, String... names) {
        Field field = findField(owner, names);
        if (field == null) return null;
        try { return field.get(owner); }
        catch (Throwable ignored) { return null; }
    }

    static boolean set(Object owner, Object value, String... names) {
        Field field = findField(owner, names);
        if (field == null) return false;
        try {
            field.set(owner, value);
            return true;
        } catch (Throwable ignored) { return false; }
    }

    static boolean setFloat(Object owner, float value, String... names) {
        Field field = findField(owner, names);
        if (field == null) return false;
        try {
            field.setFloat(owner, value);
            return true;
        } catch (Throwable ignored) { return false; }
    }

    static int intField(Object owner, int fallback, String... names) {
        Field field = findField(owner, names);
        if (field == null) return fallback;
        try { return field.getInt(owner); }
        catch (Throwable ignored) { return fallback; }
    }

    static boolean booleanField(Object owner, boolean fallback, String... names) {
        Field field = findField(owner, names);
        if (field == null) return fallback;
        try { return field.getBoolean(owner); }
        catch (Throwable ignored) { return fallback; }
    }

    static Object invoke(Object owner, String... methodNames) {
        if (owner == null) return null;
        Method method = findNoArgMethod(owner.getClass(), methodNames);
        if (method == null) return null;
        try { return method.invoke(owner); }
        catch (Throwable ignored) { return null; }
    }

    static boolean invokeBoolean(Object owner, boolean fallback, String... methodNames) {
        Object result = invoke(owner, methodNames);
        return result instanceof Boolean ? ((Boolean) result).booleanValue() : fallback;
    }

    static boolean isDisplayActive() {
        try {
            Class<?> display = Class.forName("org.lwjgl.opengl.Display");
            Method method = display.getMethod("isActive");
            Object result = method.invoke(null);
            return Boolean.TRUE.equals(result);
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean isKeyDown(int keyCode) {
        try {
            if (keyCode < 0) {
                if (keyCode < -100) return false;
                Class<?> mouse = Class.forName("org.lwjgl.input.Mouse");
                Object created = mouse.getMethod("isCreated").invoke(null);
                if (!Boolean.TRUE.equals(created)) return false;
                return Boolean.TRUE.equals(mouse.getMethod("isButtonDown", int.class)
                        .invoke(null, Integer.valueOf(keyCode + 100)));
            }
            if (keyCode == 0) return false;
            Class<?> keyboard = Class.forName("org.lwjgl.input.Keyboard");
            Object created = keyboard.getMethod("isCreated").invoke(null);
            if (!Boolean.TRUE.equals(created)) return false;
            return Boolean.TRUE.equals(keyboard.getMethod("isKeyDown", int.class)
                    .invoke(null, Integer.valueOf(keyCode)));
        } catch (Throwable ignored) {
            return false;
        }
    }

    static FileLike gameDirectory(Object minecraft) {
        Object directory = field(minecraft, "runDirectory", "gameDirectory", "mcDataDir", "gameDir", "directory");
        if (directory instanceof java.io.File) return new FileLike((java.io.File) directory);
        return new FileLike(new java.io.File(System.getProperty("user.dir", ".")));
    }

    private static Object invokeStatic(Class<?> owner, String... names) {
        Method method = findNoArgMethod(owner, names);
        if (method == null || !Modifier.isStatic(method.getModifiers())) return null;
        try { return method.invoke(null); }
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

    private static Method findNoArgMethod(Class<?> owner, String... names) {
        for (Class<?> type = owner; type != null; type = type.getSuperclass()) {
            for (String name : names) {
                try {
                    Method method = type.getDeclaredMethod(name);
                    method.setAccessible(true);
                    return method;
                } catch (Throwable ignored) { }
            }
        }
        return null;
    }

    static final class FileLike {
        final java.io.File file;
        FileLike(java.io.File file) { this.file = file; }
    }
}
