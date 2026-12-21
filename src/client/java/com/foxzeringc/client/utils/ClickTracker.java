package com.foxzeringc.client.utils;

import net.minecraft.client.Minecraft;

import java.util.ArrayDeque;

/**
 * Counts mouse clicks per second by watching the attack/use key state every rendered frame.
 * A click is registered on each released-to-pressed transition, so the accuracy depends on
 * the frame rate (it is exact while the game runs above roughly 60 FPS).
 */
public final class ClickTracker {
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>();
    private static final ArrayDeque<Long> RIGHT = new ArrayDeque<>();
    private static boolean leftDown;
    private static boolean rightDown;
    private static long lastPoll;

    private ClickTracker() {}

    /** Samples the key state. Safe to call several times per frame. */
    public static void poll() {
        long now = System.currentTimeMillis();
        if (now == lastPoll) return;
        lastPoll = now;
        Minecraft mc = Compat.mc();
        boolean l = mc.gui.screen() == null && mc.options.keyAttack.isDown();
        boolean r = mc.gui.screen() == null && mc.options.keyUse.isDown();
        if (l && !leftDown) LEFT.addLast(now);
        if (r && !rightDown) RIGHT.addLast(now);
        leftDown = l;
        rightDown = r;
        prune(LEFT, now);
        prune(RIGHT, now);
    }

    private static void prune(ArrayDeque<Long> q, long now) {
        while (!q.isEmpty() && now - q.peekFirst() > 1000) q.removeFirst();
    }

    /** @return left clicks in the last second. */
    public static int left() {
        return LEFT.size();
    }

    /** @return right clicks in the last second. */
    public static int right() {
        return RIGHT.size();
    }

    /** Clears history (used when leaving a world). */
    public static void reset() {
        LEFT.clear();
        RIGHT.clear();
        leftDown = false;
        rightDown = false;
    }
}
