package dev.tntoptimizer.core;

import java.util.Random;

/** Bağımlılıksız kendi kendine test: `javac` + `java` ile çalışır, hata varsa çıkış kodu 1. */
public final class SelfTest {

    private static int fails;

    private static void check(boolean ok, String msg) {
        if (!ok) fails++;
        System.out.println((ok ? "ok:   " : "FAIL: ") + msg);
    }

    private static final class Flat implements BlockProbe {
        final float res;

        Flat(float res) {
            this.res = res;
        }

        public float resistance(int x, int y, int z) {
            return y >= 64 ? Float.NaN : res;
        }

        public boolean outside(int x, int y, int z) {
            return y < -64 || y > 320;
        }
    }

    private static final class Gone implements BlockProbe {
        final BlockProbe b;
        final LongSet gone;

        Gone(BlockProbe b, LongSet gone) {
            this.b = b;
            this.gone = gone;
        }

        public float resistance(int x, int y, int z) {
            return gone.contains(ExplosionCore.pack(x, y, z)) ? Float.NaN : b.resistance(x, y, z);
        }

        public boolean outside(int x, int y, int z) {
            return b.outside(x, y, z);
        }
    }

    private static final class Wall implements BlockProbe {
        public float resistance(int x, int y, int z) {
            return Float.POSITIVE_INFINITY; // yüklenmemiş bölge
        }

        public boolean destroyable(int x, int y, int z, float r) {
            return false;
        }
    }

    public static void main(String[] args) {
        Rnd rnd = new Random(7)::nextFloat;

        // 1) konum paketleme
        Random r = new Random(1);
        boolean packOk = true;
        for (int i = 0; i < 20000; i++) {
            int x = r.nextInt(60_000_000) - 30_000_000, z = r.nextInt(60_000_000) - 30_000_000, y = r.nextInt(4096) - 2048;
            long p = ExplosionCore.pack(x, y, z);
            if (ExplosionCore.unpackX(p) != x || ExplosionCore.unpackY(p) != y || ExplosionCore.unpackZ(p) != z) packOk = false;
        }
        check(packOk, "pack/unpack gidiş-dönüş");

        // 2) LongSet
        LongSet s = new LongSet();
        for (long i = 0; i < 5000; i++) s.add(i * 31);
        check(s.size() == 5000 && s.contains(31 * 4999L) && !s.contains(7), "LongSet ekle/ara");
        s.clear();
        check(s.isEmpty() && !s.contains(0), "LongSet temizle");

        // 3) yığın hesap = ardışık patlama (WAVEFRONT deterministik)
        for (float res : new float[]{0.5f, 6f}) {
            for (int k : new int[]{2, 5, 20}) {
                Params p = new Params();
                p.algorithm = Algorithm.WAVEFRONT;
                Flat world = new Flat(res);
                LongSet gone = new LongSet();
                for (int i = 0; i < k; i++) {
                    ExplosionCore.compute(new Gone(world, gone), 0.5, 62.5, 0.5, 4f, false, rnd, p).forEach(gone::add);
                }
                LongSet st = StackedExplosion.compute(world, 0.5, 62.5, 0.5, 4f, k, false, rnd, p);
                check(st.size() == gone.size(), "yığın = ardışık (direnç " + res + ", k=" + k + "): " + st.size() + " / " + gone.size());
            }
        }

        // 4) ışın algoritması çalışır, büyük patlama tamamlanır
        Params rp = new Params();
        rp.algorithm = Algorithm.RAY_CACHE;
        LongSet big = ExplosionCore.compute(new Flat(0.5f), 0.5, 62.5, 0.5, 60f, false, rnd, rp);
        check(big.size() > 10000, "RAY_CACHE dev patlama (güç 60): " + big.size() + " blok");

        // 5) yüklenmemiş/aşılmaz bölge: hiçbir şey yıkılmaz
        for (Algorithm a : new Algorithm[]{Algorithm.WAVEFRONT, Algorithm.RAY_CACHE, Algorithm.AUTO}) {
            Params p = new Params();
            p.algorithm = a;
            check(ExplosionCore.compute(new Wall(), 0.5, 62.5, 0.5, 4f, false, rnd, p).size() == 0, "sert duvar " + a);
        }

        // 6) VANILLA -> null (platform kendi hesabına döner)
        Params vp = new Params();
        vp.algorithm = Algorithm.VANILLA;
        check(ExplosionCore.compute(new Flat(0.5f), 0, 62, 0, 4f, false, rnd, vp) == null, "VANILLA null döner");

        // 7) uyum kontrolcüsü
        AdaptiveController c = new AdaptiveController(0.15f);
        for (int i = 0; i < 30; i++) c.onTickInterval(50.0);
        check(c.scale() == 1f, "sağlıklı sunucuda ölçek 1");
        for (int i = 0; i < 12; i++) c.onTickInterval(120.0);
        check(c.scale() < 0.5f, "lag'da ölçek düşer: " + c.scale());
        for (int i = 0; i < 200; i++) c.onTickInterval(50.0);
        check(c.scale() == 1f, "toparlanınca ölçek 1'e döner");

        // 8) gruplayıcı
        ExplosionGrouper g = new ExplosionGrouper();
        Object w = new Object();
        for (int i = 0; i < 100; i++) g.add(w, 10 + i * 0.004, 64, 10, 4f, 1, false, null, 1.5);
        g.add(w, 200, 64, 200, 4f, 1, false, null, 1.5);
        check(g.size() == 2, "gruplayıcı yakın/uzak: " + g.size());
        int total = 0;
        for (ExplosionGrouper.Group gr : g.groups()) total += gr.k;
        check(total == 101, "gruplayıcı toplam k korunur");


        // 9) RAY_CACHE, vanilla ışın hesabıyla BİREBİR aynı sonucu vermeli; sadece daha az okur
        for (float pw : new float[]{4f, 12f, 30f}) {
            Params rc = new Params();
            rc.algorithm = Algorithm.RAY_CACHE;
            rc.adaptiveRays = false; // vanilla 16x16x16 ışın ızgarası
            Flat fw = new Flat(1.5f);
            CountingProbe cv = new CountingProbe(fw), cr = new CountingProbe(fw);
            LongSet v = ExplosionCore.vanillaBaseline(cv, 0.5, 62.5, 0.5, pw, false, new Random(99)::nextFloat);
            LongSet q = ExplosionCore.compute(cr, 0.5, 62.5, 0.5, pw, false, new Random(99)::nextFloat, rc);
            boolean same = v.size() == q.size();
            if (same) {
                long[] va = v.toArray();
                for (long k : va) if (!q.contains(k)) { same = false; break; }
            }
            check(same, "RAY_CACHE = vanilla tarzı (güç " + pw + "): " + q.size() + " blok");
            check(cr.reads < cv.reads, "okuma azalır (güç " + pw + "): " + cv.reads + " -> " + cr.reads);
        }


        // 10) çeviriler: eksik/uyumsuz yer tutucu yok, dil çözümleme ve yedek dil doğru
        java.util.List<String> probs = I18n.problems();
        check(probs.isEmpty(), "çeviri tablosu tutarlı" + (probs.isEmpty() ? "" : ": " + probs));
        check(I18n.t(I18n.Lang.EN, "yok.boyle.anahtar").equals("yok.boyle.anahtar"), "bilinmeyen anahtar anahtarın kendisini verir");
        check(I18n.resolve("auto", java.util.Locale.forLanguageTag("tr-TR")) == I18n.Lang.TR, "auto + tr yerel ayarı -> TR");
        check(I18n.resolve("de", java.util.Locale.FRENCH) == I18n.Lang.DE, "sabit dil yerel ayarı geçersiz kılar");
        check(I18n.resolve("auto", java.util.Locale.FRENCH) == I18n.Lang.EN, "desteklenmeyen dil -> EN yedeği");
        check(I18n.Lang.byCode("ru_RU", null) == I18n.Lang.RU, "ru_RU -> RU");
        check(I18n.isValidSetting("auto") && I18n.isValidSetting("es") && !I18n.isValidSetting("xx"), "ayar doğrulama");
        check(I18n.t(I18n.Lang.TR, "preset.applied", "balanced").contains("balanced"), "yer tutucu değiştirme");

        System.out.println(fails == 0 ? "TÜM TESTLER GEÇTİ" : fails + " TEST BAŞARISIZ");
        System.exit(fails == 0 ? 0 : 1);
    }
}
