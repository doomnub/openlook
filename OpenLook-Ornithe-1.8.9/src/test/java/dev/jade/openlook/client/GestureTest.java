package dev.jade.openlook.client;

/** Deterministic unit tests for the activation gesture; no Minecraft runtime is required. */
public final class GestureTest {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        Gesture gesture = new Gesture();
        check(!gesture.update(false, true, "SMART", 250, 0L), "initial state");
        check(gesture.update(true, true, "SMART", 250, 100000000L), "short press activates while held");
        check(gesture.update(false, true, "SMART", 250, 200000000L), "short press latches");
        check(!gesture.update(true, true, "SMART", 250, 300000000L), "second press cancels latch");
        check(!gesture.update(false, true, "SMART", 250, 350000000L), "cancelled release stays off");
        check(gesture.update(true, true, "SMART", 250, 500000000L), "long press starts temporarily");
        check(gesture.update(true, true, "SMART", 250, 800000000L), "long press remains active");
        check(!gesture.update(false, true, "SMART", 250, 900000000L), "long release ends");
        check(gesture.update(true, true, "SMART", 250, 1000000000L), "threshold press starts");
        check(!gesture.update(false, true, "SMART", 250, 1250000000L), "exact threshold counts as hold");
        check(gesture.update(true, true, "SMART", 250, 2000000000L), "focus test starts");
        check(!gesture.update(true, false, "SMART", 250, 2100000000L), "focus loss cancels");
        check(!gesture.update(true, true, "SMART", 250, 2110000000L), "held key does not rearm after focus loss");
        check(!gesture.update(false, true, "SMART", 250, 2120000000L), "release rearms");
        check(gesture.update(true, true, "TOGGLE", 250, 3000000000L), "toggle on");
        check(gesture.update(false, true, "TOGGLE", 250, 3100000000L), "toggle remains on");
        check(!gesture.update(true, true, "TOGGLE", 250, 3200000000L), "toggle off");
        check(gesture.update(true, true, "HOLD", 250, 4000000000L), "hold on");
        check(!gesture.update(false, true, "HOLD", 250, 4100000000L), "hold off");
        check(gesture.update(true, true, "HOLD", 250, 4200000000L), "hold focus test on");
        check(!gesture.update(true, false, "HOLD", 250, 4300000000L), "hold focus loss cancels");
        check(!gesture.update(true, true, "HOLD", 250, 4400000000L), "hold does not reactivate mid-press");
        check(!gesture.update(false, true, "HOLD", 250, 4500000000L), "hold release after focus loss");
        gesture.reset();
        check(!gesture.update(false, true, "SMART", 250, 5000000000L), "reset state");
        System.out.println("PASS: SMART, HOLD, TOGGLE, threshold, focus-loss, and reset tests");
    }
}
