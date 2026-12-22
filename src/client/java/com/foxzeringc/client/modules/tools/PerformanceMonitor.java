package com.foxzeringc.client.modules.tools;

import com.foxzeringc.client.utils.Compat;

/** Samples FPS and memory every half second into a ring buffer for the Performance Monitor tool. */
public final class PerformanceMonitor {
    /** Number of samples kept (120 samples = 60 seconds). */
    public static final int SIZE = 120;
    private static final int[] FPS = new int[SIZE];
    private static final int[] MEM_MB = new int[SIZE];
    private static int head;
    private static int count;
    private static int tick;

    private PerformanceMonitor() {}

    /** Call once per client tick. */
    public static void tick() {
        if (++tick % 10 != 0) return;
        Runtime rt = Runtime.getRuntime();
        FPS[head] = Compat.fps();
        MEM_MB[head] = (int) ((rt.totalMemory() - rt.freeMemory()) / (1024 * 1024));
        head = (head + 1) % SIZE;
        count = Math.min(SIZE, count + 1);
    }

    /** @return number of valid samples. */
    public static int count() {
        return count;
    }

    /** @return the i-th oldest FPS sample (0 = oldest). */
    public static int fps(int i) {
        return FPS[(head - count + i + SIZE * 2) % SIZE];
    }

    /** @return the i-th oldest memory sample in MB. */
    public static int mem(int i) {
        return MEM_MB[(head - count + i + SIZE * 2) % SIZE];
    }
}
