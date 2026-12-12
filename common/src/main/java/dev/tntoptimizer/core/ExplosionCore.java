package dev.tntoptimizer.core;

import java.util.function.LongConsumer;

/**
 * Patlamadan etkilenen blokları hesaplayan hızlı çekirdek. Minecraft'a bağımlılığı yoktur.
 *
 * RAY_CACHE : vanilla ile aynı ışınlar; aynı bloğa denk gelen ardışık örnekler için dünya okunmaz.
 * WAVEFRONT : enerji bloktan bloğa yayılır (Dijkstra); her blok yalnızca bir kez okunur.
 */
public final class ExplosionCore {

    private static final double STEP = 0.30000001192092896;
    private static final float WAVEFRONT_HARD_LIMIT = 24f;
    /** Vanilla ışınları 0.7-1.3 arası rastgele güç kullanır; en güçlü ışınlar kraterin sınırını belirler. */
    private static final float ENERGY_SCALE = 1.15f;

    private ExplosionCore() {}

    // ---- konum paketleme (vanilla BlockPos.asLong düzeni) ----

    public static long pack(int x, int y, int z) {
        return ((long) (x & 0x3FFFFFF) << 38) | ((long) (z & 0x3FFFFFF) << 12) | (y & 0xFFFL);
    }

    public static int unpackX(long p) {
        return (int) (p >> 38);
    }

    public static int unpackZ(long p) {
        return (int) (p << 26 >> 38);
    }

    public static int unpackY(long p) {
        return (int) (p << 52 >> 52);
    }

    public static void forEachPos(LongSet set, LongConsumer c) {
        set.forEach(c);
    }

    // ---- ana giriş ----

    /** @return etkilenen konumlar; null ise vanilla'ya bırak. */
    public static LongSet compute(BlockProbe p, double cx, double cy, double cz, float power,
                                  boolean includeAir, Rnd rnd, Params prm) {
        if (prm.algorithm == Algorithm.VANILLA) return null;
        if (!(power > 0f)) return new LongSet();

        Algorithm a = resolve(power, prm);

        long t0 = System.nanoTime();
        LongSet r = a == Algorithm.WAVEFRONT
                ? wavefront(p, cx, cy, cz, power, includeAir, prm.resistanceFactor)
                : rays(p, cx, cy, cz, power, includeAir, rnd, gridFor(power, prm.adaptiveRays));
        CoreStats.record(System.nanoTime() - t0, r.size());
        return r;
    }

    /** AUTO dahil, gerçekte kullanılacak algoritmayı (WAVEFRONT veya RAY_CACHE) döndürür. */
    public static Algorithm resolve(float power, Params prm) {
        Algorithm a = prm.algorithm;
        if (a == Algorithm.AUTO) a = power <= prm.autoMaxPower ? Algorithm.WAVEFRONT : Algorithm.RAY_CACHE;
        if (a == Algorithm.WAVEFRONT && power > WAVEFRONT_HARD_LIMIT) a = Algorithm.RAY_CACHE;
        return a;
    }

    static int gridFor(float power, boolean adaptive) {
        if (!adaptive) return 16;
        int n = (int) Math.ceil(power * 0.6f);
        return Math.max(16, Math.min(40, n));
    }

    // ---- RAY_CACHE ----

    private static final double[][] DIRS = new double[64][];

    private static double[] dirs(int n) {
        double[] c = DIRS[n];
        if (c != null) return c;
        int count = n * n * n - (n - 2) * (n - 2) * (n - 2);
        double[] out = new double[count * 3];
        int i = 0;
        for (int j = 0; j < n; j++) {
            for (int k = 0; k < n; k++) {
                for (int l = 0; l < n; l++) {
                    if (j == 0 || j == n - 1 || k == 0 || k == n - 1 || l == 0 || l == n - 1) {
                        double dx = j / (double) (n - 1) * 2.0 - 1.0;
                        double dy = k / (double) (n - 1) * 2.0 - 1.0;
                        double dz = l / (double) (n - 1) * 2.0 - 1.0;
                        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
                        out[i++] = dx / len;
                        out[i++] = dy / len;
                        out[i++] = dz / len;
                    }
                }
            }
        }
        DIRS[n] = out;
        return out;
    }

    static LongSet rays(BlockProbe p, double cx, double cy, double cz, float power,
                        boolean includeAir, Rnd rnd, int grid) {
        double[] d = dirs(grid);
        LongSet out = new LongSet();
        int rayCount = d.length / 3;
        for (int r = 0; r < rayCount; r++) {
            double sx = d[3 * r] * STEP, sy = d[3 * r + 1] * STEP, sz = d[3 * r + 2] * STEP;
            float f = power * (0.7f + rnd.nextFloat() * 0.6f);
            double x = cx, y = cy, z = cz;
            int lx = Integer.MIN_VALUE, ly = 0, lz = 0;
            float res = Float.NaN;
            boolean added = false;
            for (; f > 0f; f -= 0.22500001f) {
                int bx = (int) Math.floor(x), by = (int) Math.floor(y), bz = (int) Math.floor(z);
                if (bx != lx || by != ly || bz != lz) {
                    if (p.outside(bx, by, bz)) break;
                    lx = bx;
                    ly = by;
                    lz = bz;
                    res = p.resistance(bx, by, bz);
                    added = false;
                }
                boolean air = Float.isNaN(res);
                if (!air) f -= (res + 0.3f) * 0.3f;
                if (f > 0f && !added && (includeAir || !air) && p.destroyable(bx, by, bz, f)) {
                    out.add(pack(bx, by, bz));
                    added = true;
                }
                x += sx;
                y += sy;
                z += sz;
            }
        }
        return out;
    }

    // ---- WAVEFRONT ----

    private static final int[] NX = new int[26], NY = new int[26], NZ = new int[26];
    private static final float[] NL = new float[26];

    static {
        int i = 0;
        for (int dx = -1; dx <= 1; dx++)
            for (int dy = -1; dy <= 1; dy++)
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) continue;
                    NX[i] = dx;
                    NY[i] = dy;
                    NZ[i] = dz;
                    NL[i] = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
                    i++;
                }
    }

    private static final class Heap {
        long[] k = new long[1024];
        float[] p = new float[1024];
        int n;
        long topK;
        float topP;

        void push(long key, float pri) {
            if (n == k.length) {
                k = java.util.Arrays.copyOf(k, n * 2);
                p = java.util.Arrays.copyOf(p, n * 2);
            }
            int i = n++;
            while (i > 0) {
                int par = (i - 1) >> 1;
                if (p[par] >= pri) break;
                k[i] = k[par];
                p[i] = p[par];
                i = par;
            }
            k[i] = key;
            p[i] = pri;
        }

        boolean pop() {
            if (n == 0) return false;
            topK = k[0];
            topP = p[0];
            n--;
            if (n > 0) {
                long lk = k[n];
                float lp = p[n];
                int i = 0;
                while (true) {
                    int c = 2 * i + 1;
                    if (c >= n) break;
                    if (c + 1 < n && p[c + 1] > p[c]) c++;
                    if (p[c] <= lp) break;
                    k[i] = k[c];
                    p[i] = p[c];
                    i = c;
                }
                k[i] = lk;
                p[i] = lp;
            }
            return true;
        }
    }

    static LongSet wavefront(BlockProbe p, double cx, double cy, double cz, float power,
                             boolean includeAir, float rf) {
        LongSet out = new LongSet();
        int sx = (int) Math.floor(cx), sy = (int) Math.floor(cy), sz = (int) Math.floor(cz);
        long start = pack(sx, sy, sz);
        LongFloatMap best = new LongFloatMap();
        Heap h = new Heap();
        float e0 = power * ENERGY_SCALE;
        best.put(start, e0);
        h.push(start, e0);

        while (h.pop()) {
            long key = h.topK;
            float e = h.topP;
            if (e < best.get(key)) continue;
            int x = unpackX(key), y = unpackY(key), z = unpackZ(key);

            float res = p.resistance(x, y, z);
            float eFace = key == start ? e : e + 0.375f; // blok giriş yüzündeki enerji
            float after;
            if (Float.isNaN(res)) {
                if (includeAir && eFace > 0f && p.destroyable(x, y, z, eFace)) out.add(key);
                after = e;
            } else {
                float cost = res + 0.3f;
                float firstSample = eFace - cost * 0.3f;
                if (firstSample > 0f && p.destroyable(x, y, z, firstSample)) out.add(key);
                after = e - cost * rf;
            }
            if (after <= 0.375f) continue;

            for (int i = 0; i < 26; i++) {
                float ne = after - 0.75f * NL[i];
                if (ne + 0.375f <= 0f) continue;
                int nx = x + NX[i], ny = y + NY[i], nz = z + NZ[i];
                if (p.outside(nx, ny, nz)) continue;
                long nk = pack(nx, ny, nz);
                if (ne > best.get(nk)) {
                    best.put(nk, ne);
                    h.push(nk, ne);
                }
            }
        }
        return out;
    }

    /**
     * Vanilla'nın ışın hesabını birebir taklit eder: her örnekte dünya okunur, önbellek yoktur.
     * Yalnızca karşılaştırma (bench) ve test içindir; üretimde kullanılmaz.
     */
    public static LongSet vanillaBaseline(BlockProbe p, double cx, double cy, double cz, float power,
                                          boolean includeAir, Rnd rnd) {
        double[] d = dirs(16);
        LongSet out = new LongSet();
        int rayCount = d.length / 3;
        for (int r = 0; r < rayCount; r++) {
            double sx = d[3 * r] * STEP, sy = d[3 * r + 1] * STEP, sz = d[3 * r + 2] * STEP;
            float f = power * (0.7f + rnd.nextFloat() * 0.6f);
            double x = cx, y = cy, z = cz;
            for (; f > 0f; f -= 0.22500001f) {
                int bx = (int) Math.floor(x), by = (int) Math.floor(y), bz = (int) Math.floor(z);
                if (p.outside(bx, by, bz)) break;
                float res = p.resistance(bx, by, bz);
                boolean air = Float.isNaN(res);
                if (!air) f -= (res + 0.3f) * 0.3f;
                if (f > 0f && (includeAir || !air) && p.destroyable(bx, by, bz, f)) out.add(pack(bx, by, bz));
                x += sx;
                y += sy;
                z += sz;
            }
        }
        return out;
    }
}
