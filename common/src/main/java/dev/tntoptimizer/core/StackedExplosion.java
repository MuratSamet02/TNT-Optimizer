package dev.tntoptimizer.core;

/**
 * Aynı noktada art arda patlayan k özdeş TNT'nin toplam etkisini tek seferde hesaplar.
 *
 * Vanilla'da her patlama bir öncekinin açtığı boşluğu "hava" görür ve daha derine iner; krater
 * birkaç patlamadan sonra doyar (artık yeni blok yıkılmaz). Burada aynı ardışık işlem yapılır
 * ama doyma noktasında DURULUR: 1000 TNT için 1000 hesap yerine ~5-10 hesap yeterlidir.
 */
public final class StackedExplosion {

    private static final int MAX_ITER_WAVEFRONT = 32;
    private static final int MAX_ITER_RAYS = 10;

    private StackedExplosion() {}

    /** Önceki turlarda yıkılan konumlar hava sayılır. */
    private static final class Cleared implements BlockProbe {
        final BlockProbe base;
        final LongSet cleared;

        Cleared(BlockProbe base, LongSet cleared) {
            this.base = base;
            this.cleared = cleared;
        }

        @Override
        public float resistance(int x, int y, int z) {
            if (!cleared.isEmpty() && cleared.contains(ExplosionCore.pack(x, y, z))) return Float.NaN;
            return base.resistance(x, y, z);
        }

        @Override
        public boolean destroyable(int x, int y, int z, float remaining) {
            return base.destroyable(x, y, z, remaining);
        }

        @Override
        public boolean outside(int x, int y, int z) {
            return base.outside(x, y, z);
        }
    }

    /** @return etkilenen konumlar (k patlamanın birleşimi); null ise vanilla'ya bırak. */
    public static LongSet compute(BlockProbe base, double cx, double cy, double cz, float power, int k,
                                  boolean includeAir, Rnd rnd, Params prm) {
        if (k <= 1) return ExplosionCore.compute(base, cx, cy, cz, power, includeAir, rnd, prm);
        if (prm.algorithm == Algorithm.VANILLA) return null;
        if (!(power > 0f)) return new LongSet();

        boolean wave = ExplosionCore.resolve(power, prm) == Algorithm.WAVEFRONT;
        int maxIter = Math.min(k, wave ? MAX_ITER_WAVEFRONT : MAX_ITER_RAYS);

        LongSet all = new LongSet();
        Cleared probe = new Cleared(base, all);
        for (int i = 0; i < maxIter; i++) {
            LongSet r = ExplosionCore.compute(probe, cx, cy, cz, power, false, rnd, prm);
            int before = all.size();
            r.forEach(all::add);
            if (all.size() == before) break; // doyma: yeni blok yok
        }
        if (includeAir) { // yangın için: son boşluktaki hava konumları
            ExplosionCore.compute(probe, cx, cy, cz, power, true, rnd, prm).forEach(all::add);
        }
        return all;
    }
}
