package dev.tntoptimizer.core;

/** Basit istatistikler (yalnızca sunucu ana thread'i yazar). */
public final class CoreStats {
    public static long explosions;
    public static long nanos;
    public static long blocks;

    private CoreStats() {}

    static void record(long ns, int b) {
        explosions++;
        nanos += ns;
        blocks += b;
    }

    public static void reset() {
        explosions = 0;
        nanos = 0;
        blocks = 0;
    }

    public static double avgMicros() {
        return explosions == 0 ? 0 : nanos / 1000.0 / explosions;
    }
}
