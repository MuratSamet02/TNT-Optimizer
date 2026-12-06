package dev.tntoptimizer.core;

import java.util.Arrays;
import java.util.function.LongConsumer;

/** Kutulama yapmayan, açık adreslemeli long kümesi. */
public final class LongSet {
    private long[] keys = new long[256];
    private boolean[] used = new boolean[256];
    private int size;

    static int hash(long k) {
        k ^= k >>> 33;
        k *= 0xff51afd7ed558ccdL;
        k ^= k >>> 33;
        return (int) k;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public boolean add(long k) {
        if ((size + 1) * 2 > keys.length) grow();
        int m = keys.length - 1;
        int i = hash(k) & m;
        while (used[i]) {
            if (keys[i] == k) return false;
            i = (i + 1) & m;
        }
        used[i] = true;
        keys[i] = k;
        size++;
        return true;
    }

    public boolean contains(long k) {
        if (size == 0) return false;
        int m = keys.length - 1;
        int i = hash(k) & m;
        while (used[i]) {
            if (keys[i] == k) return true;
            i = (i + 1) & m;
        }
        return false;
    }

    public void clear() {
        if (size == 0) return;
        if (keys.length > 1 << 16) {
            keys = new long[256];
            used = new boolean[256];
        } else {
            Arrays.fill(used, false);
        }
        size = 0;
    }

    public void forEach(LongConsumer c) {
        for (int i = 0; i < keys.length; i++) if (used[i]) c.accept(keys[i]);
    }

    public long[] toArray() {
        long[] out = new long[size];
        int n = 0;
        for (int i = 0; i < keys.length; i++) if (used[i]) out[n++] = keys[i];
        return out;
    }

    private void grow() {
        long[] ok = keys;
        boolean[] ou = used;
        keys = new long[ok.length * 2];
        used = new boolean[ok.length * 2];
        size = 0;
        for (int i = 0; i < ok.length; i++) if (ou[i]) add(ok[i]);
    }
}
