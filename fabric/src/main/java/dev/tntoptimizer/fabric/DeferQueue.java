package dev.tntoptimizer.fabric;

import java.util.ArrayDeque;

/**
 * Fabric yoğun patlama ERTELEME (deneysel, varsayılan kapalı). Bir tick'te eşiği aşan TNT patlamaları iptal edilmez;
 * sonraki tick'lerin sonunda sırayla (tick başına en fazla eşik kadar) gerçekleştirilir. Gruplama değil, yük yayma.
 */
public final class DeferQueue {

    private static final ArrayDeque<Runnable> QUEUE = new ArrayDeque<>();
    private static long lastTick = Long.MIN_VALUE;
    private static int count;
    private static boolean warned;

    /** İç çağrıların (yığın döngüsü, yeniden oynatma) tekrar ertelenmesini engeller. */
    public static boolean bypass;

    private DeferQueue() {}

    /** Bu tick'teki patlama sayısını artırır; eşik aşıldıysa true. */
    public static boolean over(long gameTime) {
        if (gameTime != lastTick) {
            lastTick = gameTime;
            count = 0;
        }
        return ++count > TntConfig.denseDeferThreshold;
    }

    public static void add(Runnable r) {
        QUEUE.addLast(r);
    }

    public static int size() {
        return QUEUE.size();
    }

    public static void clear() {
        QUEUE.clear();
    }

    /** Her tick sonunda en fazla eşik kadar ertelenmiş patlamayı gerçekleştirir. */
    public static void drain() {
        if (QUEUE.isEmpty()) return;
        int n = TntConfig.denseDeferThreshold;
        for (int i = 0; i < n && !QUEUE.isEmpty(); i++) {
            Runnable r = QUEUE.pollFirst();
            boolean prev = bypass;
            bypass = true;
            try {
                r.run();
            } catch (Throwable t) {
                if (!warned) {
                    warned = true;
                    System.err.println("[TNTOptimizer] Ertelenmiş patlama hata verdi: " + t);
                }
            } finally {
                bypass = prev;
            }
        }
    }
}
