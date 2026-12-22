package dev.tntoptimizer.fabric;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.tntoptimizer.core.Algorithm;
import dev.tntoptimizer.core.Params;
import java.util.function.Supplier;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** config/tntoptimizer.json — hem sunucu hem istemci aynı dosyayı kullanır. */
public final class TntConfig {

    public static boolean enabled = true;
    public static boolean allExplosions = false;
    public static Algorithm algorithm = Algorithm.AUTO;
    public static float autoMaxPower = 5f;
    public static float resistanceFactor = 1.0f;
    public static boolean adaptiveRays = true;
    public static boolean reduceParticles = true;
    public static int particleBudget = 200;
    public static boolean adaptive = true;
    public static boolean mergeTnt = true;
    public static int maxMergedExplosions = 128;
    public static int particleCullDistance = 64;
    public static boolean limitTntRender = true;
    public static int tntRenderBudget = 150;
    public static int tntRenderDistance = 64;
    /** Deneysel: büyük patlamaların blok kaldırmasını tick'lere yay (varsayılan kapalı, ölçülmedi). */
    public static boolean deferBlocks = false;
    public static int deferBlocksPerTick = 20000;
    /** Deneysel: tick başına eşiği aşan TNT patlamalarını sonraki tick'lere ertele (iptal yok; varsayılan kapalı). */
    public static boolean denseDefer = false;
    public static int denseDeferThreshold = 24;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static final class Data {
        boolean enabled = true;
        boolean allExplosions = false;
        String algorithm = "AUTO";
        float autoMaxPower = 5f;
        float resistanceFactor = 1.0f;
        boolean adaptiveRays = true;
        boolean reduceParticles = true;
        int particleBudget = 200;
        boolean adaptive = true;
        boolean mergeTnt = true;
        int maxMergedExplosions = 128;
        int particleCullDistance = 64;
        boolean limitTntRender = true;
        int tntRenderBudget = 150;
        int tntRenderDistance = 64;
        boolean deferBlocks = false;
        int deferBlocksPerTick = 20000;
        boolean denseDefer = false;
        int denseDeferThreshold = 24;
    }

    public static final String[] PRESETS = {"Birebir vanilla", "Dengeli", "Performans", "Düşük sistem"};
    public static int preset = 1;

    /** 0 = birebir vanilla, 1 = dengeli, 2 = performans, 3 = düşük sistem. Kaydetmek çağıranın işidir. */
    public static void applyPreset(int i) {
        preset = Math.floorMod(i, PRESETS.length);
        switch (preset) {
            case 0 -> {
                algorithm = Algorithm.RAY_CACHE; adaptive = false; mergeTnt = true;
                reduceParticles = false; limitTntRender = false;
            }
            case 1 -> {
                algorithm = Algorithm.AUTO; autoMaxPower = 5f; adaptive = true; mergeTnt = true;
                reduceParticles = true; particleBudget = 200; particleCullDistance = 64;
                limitTntRender = true; tntRenderBudget = 150; tntRenderDistance = 64;
            }
            case 2 -> {
                algorithm = Algorithm.AUTO; autoMaxPower = 8f; adaptive = true; mergeTnt = true;
                reduceParticles = true; particleBudget = 100; particleCullDistance = 48;
                limitTntRender = true; tntRenderBudget = 100; tntRenderDistance = 48;
            }
            default -> {
                algorithm = Algorithm.WAVEFRONT; autoMaxPower = 8f; adaptive = true; mergeTnt = true;
                reduceParticles = true; particleBudget = 50; particleCullDistance = 32;
                limitTntRender = true; tntRenderBudget = 50; tntRenderDistance = 32;
            }
        }
    }

    private TntConfig() {}

    /** Platform (Fabric/NeoForge) kendi ayar klasörünü buraya verir. */
    public static Supplier<Path> configDir = () -> Path.of("config");

    private static Path file() {
        return configDir.get().resolve("tntoptimizer.json");
    }

    public static Params params() {
        Params p = new Params();
        p.algorithm = algorithm;
        p.autoMaxPower = autoMaxPower;
        p.resistanceFactor = resistanceFactor;
        p.adaptiveRays = adaptiveRays;
        if (adaptive) {
            float sc = ExplosionHook.scale();
            if (sc < 1f) {
                // sunucu yorulunca daha ucuz yönteme (WAVEFRONT) daha büyük güçlerde de geç
                p.autoMaxPower = Math.min(24f, autoMaxPower + (24f - autoMaxPower) * (1f - sc) * 0.6f);
                if (sc < 0.5f) p.adaptiveRays = false;
            }
        }
        return p;
    }

    public static void load() {
        Path f = file();
        if (!Files.exists(f)) {
            save();
            return;
        }
        try (Reader r = Files.newBufferedReader(f, StandardCharsets.UTF_8)) {
            Data d = GSON.fromJson(r, Data.class);
            if (d == null) return;
            enabled = d.enabled;
            allExplosions = d.allExplosions;
            algorithm = Algorithm.parse(d.algorithm == null ? "AUTO" : d.algorithm, Algorithm.AUTO);
            autoMaxPower = Math.max(1f, Math.min(24f, d.autoMaxPower));
            resistanceFactor = Math.max(0.1f, Math.min(10f, d.resistanceFactor));
            adaptiveRays = d.adaptiveRays;
            reduceParticles = d.reduceParticles;
            particleBudget = Math.max(10, d.particleBudget);
            adaptive = d.adaptive;
            mergeTnt = d.mergeTnt;
            maxMergedExplosions = Math.max(1, Math.min(1000, d.maxMergedExplosions));
            particleCullDistance = Math.max(0, d.particleCullDistance);
            limitTntRender = d.limitTntRender;
            tntRenderBudget = Math.max(10, d.tntRenderBudget);
            tntRenderDistance = Math.max(16, d.tntRenderDistance);
            deferBlocks = d.deferBlocks;
            deferBlocksPerTick = Math.max(500, d.deferBlocksPerTick);
            denseDefer = d.denseDefer;
            denseDeferThreshold = Math.max(1, Math.min(1000, d.denseDeferThreshold == 0 ? 24 : d.denseDeferThreshold));
        } catch (Exception e) {
            System.err.println("[TNTOptimizer] Ayar dosyası okunamadı, varsayılanlar kullanılıyor: " + e);
        }
    }

    public static void save() {
        Data d = new Data();
        d.enabled = enabled;
        d.allExplosions = allExplosions;
        d.algorithm = algorithm.name();
        d.autoMaxPower = autoMaxPower;
        d.resistanceFactor = resistanceFactor;
        d.adaptiveRays = adaptiveRays;
        d.reduceParticles = reduceParticles;
        d.particleBudget = particleBudget;
        d.adaptive = adaptive;
        d.mergeTnt = mergeTnt;
        d.maxMergedExplosions = maxMergedExplosions;
        d.particleCullDistance = particleCullDistance;
        d.limitTntRender = limitTntRender;
        d.tntRenderBudget = tntRenderBudget;
        d.tntRenderDistance = tntRenderDistance;
        d.deferBlocks = deferBlocks;
        d.deferBlocksPerTick = deferBlocksPerTick;
        d.denseDefer = denseDefer;
        d.denseDeferThreshold = denseDeferThreshold;
        try (Writer w = Files.newBufferedWriter(file(), StandardCharsets.UTF_8)) {
            GSON.toJson(d, w);
        } catch (Exception e) {
            System.err.println("[TNTOptimizer] Ayar dosyası yazılamadı: " + e);
        }
    }
}
