package dev.jade.openlook.client;

/** Blossom-style SMART tap/hold gesture, with optional explicit HOLD and TOGGLE modes. */
public final class Gesture {
    private boolean down;
    private boolean latched;
    private boolean cancelPress;
    private long pressedAt;

    public boolean update(boolean held, boolean allowed, String mode, int thresholdMs, long now) {
        if (!allowed) {
            latched = false;
            cancelPress = true;
            down = held;
            return false;
        }
        if ("HOLD".equalsIgnoreCase(mode)) {
            boolean active = held && !cancelPress;
            if (!held) cancelPress = false;
            down = held;
            latched = false;
            return active;
        }
        if ("TOGGLE".equalsIgnoreCase(mode)) {
            if (held && !down) latched = !latched;
            down = held;
            return latched;
        }
        if (held && !down) {
            pressedAt = now;
            cancelPress = latched;
            latched = false;
        }
        if (!held && down) {
            if (!cancelPress && now - pressedAt < thresholdMs * 1000000L) latched = true;
            cancelPress = false;
        }
        down = held;
        return latched || (held && !cancelPress);
    }

    public void reset() {
        down = false;
        latched = false;
        cancelPress = false;
        pressedAt = 0L;
    }
}
