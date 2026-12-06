package dev.tntoptimizer.core;

/** long -> float, açık adreslemeli harita. Olmayan anahtar için -Infinity döner. */
final class LongFloatMap {
    private long[] keys = new long[1024];
    private float[] vals = new float[1024];
    private boolean[] used = new boolean[1024];
    private int size;

    float get(long k) {
        int m = keys.length - 1;
        int i = LongSet.hash(k) & m;
        while (used[i]) {
            if (keys[i] == k) return vals[i];
            i = (i + 1) & m;
        }
        return Float.NEGATIVE_INFINITY;
    }

    void put(long k, float v) {
        if ((size + 1) * 2 > keys.length) grow();
        int m = keys.length - 1;
        int i = LongSet.hash(k) & m;
        while (used[i]) {
            if (keys[i] == k) {
                vals[i] = v;
                return;
            }
            i = (i + 1) & m;
        }
        used[i] = true;
        keys[i] = k;
        vals[i] = v;
        size++;
    }

    private void grow() {
        long[] ok = keys;
        float[] ov = vals;
        boolean[] ou = used;
        keys = new long[ok.length * 2];
        vals = new float[ok.length * 2];
        used = new boolean[ok.length * 2];
        size = 0;
        for (int i = 0; i < ok.length; i++) if (ou[i]) put(ok[i], ov[i]);
    }
}
