package dev.tntoptimizer.fabric;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.tntoptimizer.core.Algorithm;
import dev.tntoptimizer.core.Params;
import net.fabricmc.loader.api.FabricLoader;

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
    }

    private TntConfig() {}

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("tntoptimizer.json");
    }

    public static Params params() {
        Params p = new Params();
        p.algorithm = algorithm;
        p.autoMaxPower = autoMaxPower;
        p.resistanceFactor = resistanceFactor;
        p.adaptiveRays = adaptiveRays;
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
        try (Writer w = Files.newBufferedWriter(file(), StandardCharsets.UTF_8)) {
            GSON.toJson(d, w);
        } catch (Exception e) {
            System.err.println("[TNTOptimizer] Ayar dosyası yazılamadı: " + e);
        }
    }
}
