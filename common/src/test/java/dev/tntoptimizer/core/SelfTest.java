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

    /** Rastgele ama deterministik arazi: hava boşlukları, taş, toprak, su (100) ve obsidyen. */
    private static final class Noise implements BlockProbe {
        final long seed;

        Noise(long seed) {
            this.seed = seed;
        }

        public float resistance(int x, int y, int z) {
            if (y >= 64) return Float.NaN;
            long h = (x * 73856093L) ^ (y * 19349663L) ^ (z * 83492791L) ^ seed;
            h *= 0x9E3779B97F4A7C15L;
            h ^= h >>> 29;
            int v = (int) Long.remainderUnsigned(h, 100);
            if (v < 10) return Float.NaN;   // mağara havası
            if (v < 60) return 1.5f;        // taş
            if (v < 80) return 0.5f;        // toprak
            if (v < 90) return 100f;        // suya gömülü blok
            return 1200f;                   // obsidyen
        }

        public boolean outside(int x, int y, int z) {
            return y < -64 || y > 320;
        }
    }

    private static LongSet run(BlockProbe w, Algorithm a, double x, double y, double z, float pw, long seed, boolean adaptive) {
        Params p = new Params();
        p.algorithm = a;
        p.adaptiveRays = adaptive;
        return ExplosionCore.compute(w, x, y, z, pw, false, new Random(seed)::nextFloat, p);
    }

    private static boolean sameSet(LongSet a, LongSet b) {
        if (a.size() != b.size()) return false;
        for (long k : a.toArray()) if (!b.contains(k)) return false;
        return true;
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


        // 11) ALTIN KRATER: sabit tohum + sabit dünya -> sabit blok sayısı (gerileme alarmı; değerler 1.4.3 çıktısıdır)
        Object[][] golden = {
                {0.5f, 4f, Algorithm.RAY_CACHE, 145}, {0.5f, 4f, Algorithm.WAVEFRONT, 105},
                {1.5f, 12f, Algorithm.RAY_CACHE, 520}, {1.5f, 12f, Algorithm.WAVEFRONT, 1107},
                {6f, 30f, Algorithm.RAY_CACHE, 402}, {6f, 30f, Algorithm.WAVEFRONT, 402}};
        for (Object[] gc : golden) {
            int got = run(new Flat((Float) gc[0]), (Algorithm) gc[2], 0.5, 62.5, 0.5, (Float) gc[1], 42, false).size();
            check(got == (Integer) gc[3], "altın krater " + gc[2] + " direnç " + gc[0] + " güç " + gc[1] + ": " + got + " (beklenen " + gc[3] + ")");
        }

        // 12) FUZZ: rastgele arazi/güç/konum; RAY_CACHE vanilla ile birebir, okuma ≤ vanilla
        Random fr = new Random(1234);
        int fuzzBad = 0, readBad = 0;
        String firstBad = "";
        for (int i = 0; i < 60; i++) {
            Noise nz = new Noise(i * 7919L + 1);
            float pw = 1f + fr.nextFloat() * 29f;
            double cx = fr.nextInt(101) - 50 + 0.5, cy = 40 + fr.nextInt(31) + 0.5, cz = fr.nextInt(101) - 50 + 0.5;
            CountingProbe cv = new CountingProbe(nz), cr = new CountingProbe(nz);
            LongSet v = ExplosionCore.vanillaBaseline(cv, cx, cy, cz, pw, false, new Random(i)::nextFloat);
            Params rc = new Params();
            rc.algorithm = Algorithm.RAY_CACHE;
            rc.adaptiveRays = false;
            LongSet q = ExplosionCore.compute(cr, cx, cy, cz, pw, false, new Random(i)::nextFloat, rc);
            if (!sameSet(v, q)) {
                if (fuzzBad++ == 0) firstBad = "vaka " + i + " güç " + pw + " (" + v.size() + " != " + q.size() + ")";
            }
            if (cr.reads > cv.reads) readBad++;
        }
        check(fuzzBad == 0, "fuzz: RAY_CACHE = vanilla (60 vaka)" + (fuzzBad == 0 ? "" : ", ilk fark: " + firstBad));
        check(readBad == 0, "fuzz: RAY_CACHE okuması vanilla'yı aşmaz");

        // 13) DEĞİŞMEZLER: yıkılan her blok gerçekten blok, dünya içinde ve erişim yarıçapında; sonuç deterministik
        int invBad = 0, detBad = 0;
        for (Algorithm al : new Algorithm[]{Algorithm.WAVEFRONT, Algorithm.RAY_CACHE, Algorithm.AUTO}) {
            for (int i = 0; i < 25; i++) {
                Noise nz = new Noise(i * 104729L + 3);
                float pw = 1f + (i % 10) * 3f;
                double cx = (i * 13 % 40) + 0.5, cy = 50 + (i % 14) + 0.5, cz = (i * 29 % 40) + 0.5;
                LongSet a = run(nz, al, cx, cy, cz, pw, i, true);
                LongSet b = run(nz, al, cx, cy, cz, pw, i, true);
                if (!sameSet(a, b)) detBad++;
                double reach = pw * 1.3 + 2.0;
                for (long k : a.toArray()) {
                    int x = ExplosionCore.unpackX(k), y = ExplosionCore.unpackY(k), z = ExplosionCore.unpackZ(k);
                    double d = Math.sqrt((x + 0.5 - cx) * (x + 0.5 - cx) + (y + 0.5 - cy) * (y + 0.5 - cy) + (z + 0.5 - cz) * (z + 0.5 - cz));
                    if (Float.isNaN(nz.resistance(x, y, z)) || nz.outside(x, y, z) || d > reach) invBad++;
                }
            }
        }
        check(invBad == 0, "değişmez: hava/dünya dışı/yarıçap dışı blok yok (" + invBad + " ihlal)");
        check(detBad == 0, "değişmez: aynı tohum aynı sonuç (" + detBad + " fark)");

        // 14) dünya sınırı: outside() olan hücrelere asla dokunulmaz
        BlockProbe floor = new BlockProbe() {
            public float resistance(int x, int y, int z) {
                return y >= 64 ? Float.NaN : 0.5f;
            }

            public boolean outside(int x, int y, int z) {
                return y < 58;
            }
        };
        boolean floorOk = true;
        for (Algorithm al : new Algorithm[]{Algorithm.WAVEFRONT, Algorithm.RAY_CACHE}) {
            for (long k : run(floor, al, 0.5, 62.5, 0.5, 10f, 5, false).toArray()) {
                if (ExplosionCore.unpackY(k) < 58) floorOk = false;
            }
        }
        check(floorOk, "dünya sınırının dışı yıkılmaz");

        // 15) güç arttıkça krater küçülmez (vanilla ile birebir olan RAY_CACHE'te)
        int prev = -1;
        boolean mono = true;
        for (float pw : new float[]{2f, 4f, 8f, 16f}) {
            int n = run(new Flat(1.5f), Algorithm.RAY_CACHE, 0.5, 62.5, 0.5, pw, 42, false).size();
            if (n < prev) mono = false;
            prev = n;
        }
        check(mono, "krater güçle azalmaz");

        // 16) WAVEFRONT küçük güçte vanilla'ya yakın (AUTO bu aralıkta onu kullanır): 0.5x-1.5x
        boolean near = true;
        for (float pw : new float[]{3f, 5f}) {
            int vn = ExplosionCore.vanillaBaseline(new Flat(1.5f), 0.5, 62.5, 0.5, pw, false, new Random(42)::nextFloat).size();
            int wn = run(new Flat(1.5f), Algorithm.WAVEFRONT, 0.5, 62.5, 0.5, pw, 42, true).size();
            if (wn < vn * 0.5 || wn > vn * 1.5) near = false;
        }
        check(near, "WAVEFRONT güç ≤ 5'te vanilla'nın 0.5x-1.5x aralığında");

        System.out.println(fails == 0 ? "TÜM TESTLER GEÇTİ" : fails + " TEST BAŞARISIZ");
        System.exit(fails == 0 ? 0 : 1);
    }
}
