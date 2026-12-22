package dev.tntoptimizer.fabric;

import java.util.ArrayDeque;

/** Fabric: büyük patlamaların blok kaldırma işini birkaç tick'e yayan kuyruk (deneysel, varsayılan kapalı). */
public final class BlockQueue {

    private record Item(Runnable run, int size) {}

    private static final ArrayDeque<Item> QUEUE = new ArrayDeque<>();
    private static boolean warned;

    /** Bölünmüş parçanın kendi çağrısında tekrar bölünmesini engeller. */
    public static boolean reentrant;

    private BlockQueue() {}

    public static void add(Runnable run, int size) {
        QUEUE.addLast(new Item(run, size));
    }

    public static int size() {
        return QUEUE.size();
    }

    public static void clear() {
        QUEUE.clear();
    }

    /** Her sunucu tick'inin sonunda: en fazla ~deferBlocksPerTick blok işler (sadece tick başında kuyrukta olanlar). */
    public static void drain() {
        if (QUEUE.isEmpty()) return;
        int budget = TntConfig.deferBlocksPerTick;
        int count = QUEUE.size();
        for (int i = 0; i < count && budget > 0 && !QUEUE.isEmpty(); i++) {
            Item it = QUEUE.pollFirst();
            budget -= Math.min(it.size(), TntConfig.deferBlocksPerTick);
            try {
                it.run().run(); // kalan büyükse HEAD enjeksiyonu yine böler, artığı kuyruğun sonuna ekler
            } catch (Throwable t) {
                if (!warned) {
                    warned = true;
                    System.err.println("[TNTOptimizer] Ertelenmiş blok kaldırma hata verdi: " + t);
                }
            }
        }
    }
}
