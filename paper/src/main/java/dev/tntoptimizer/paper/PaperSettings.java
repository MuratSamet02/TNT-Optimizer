package dev.tntoptimizer.paper;

import dev.tntoptimizer.core.Algorithm;
import dev.tntoptimizer.core.Params;
import org.bukkit.configuration.file.FileConfiguration;

public final class PaperSettings {

    private final TntOptimizerPlugin plugin;

    public boolean enabled;
    public boolean tntOnly;
    public boolean engine;
    public Algorithm algorithm;
    public float autoMaxPower;
    public float resistanceFactor;
    public boolean adaptiveRays;
    public int blocksPerTick;
    public int dropPercent;
    public boolean mergeDrops;
    public boolean fire;
    public boolean damageEntities;
    public int explosionsPerTick;
    public int effectsPerTick;

    public PaperSettings(TntOptimizerPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.reloadConfig();
        FileConfiguration c = plugin.getConfig();
        enabled = c.getBoolean("enabled", true);
        tntOnly = c.getBoolean("tnt-only", true);
        engine = c.getBoolean("engine", true);
        algorithm = Algorithm.parse(c.getString("algorithm", "AUTO"), Algorithm.AUTO);
        autoMaxPower = (float) Math.max(1.0, Math.min(24.0, c.getDouble("auto-wavefront-max-power", 5.0)));
        resistanceFactor = (float) Math.max(0.1, Math.min(10.0, c.getDouble("resistance-factor", 1.0)));
        adaptiveRays = c.getBoolean("adaptive-rays", true);
        blocksPerTick = Math.max(500, c.getInt("blocks-per-tick", 40000));
        dropPercent = Math.max(0, Math.min(100, c.getInt("drop-percent", 100)));
        mergeDrops = c.getBoolean("merge-drops", true);
        fire = c.getBoolean("fire", false);
        damageEntities = c.getBoolean("damage-entities", true);
        explosionsPerTick = Math.max(0, c.getInt("explosions-per-tick", 0));
        effectsPerTick = Math.max(0, c.getInt("effects-per-tick", 6));
    }

    public void save() {
        FileConfiguration c = plugin.getConfig();
        c.set("enabled", enabled);
        c.set("tnt-only", tntOnly);
        c.set("engine", engine);
        c.set("algorithm", algorithm.name());
        c.set("auto-wavefront-max-power", autoMaxPower);
        c.set("resistance-factor", resistanceFactor);
        c.set("adaptive-rays", adaptiveRays);
        c.set("blocks-per-tick", blocksPerTick);
        c.set("drop-percent", dropPercent);
        c.set("merge-drops", mergeDrops);
        c.set("fire", fire);
        c.set("damage-entities", damageEntities);
        c.set("explosions-per-tick", explosionsPerTick);
        c.set("effects-per-tick", effectsPerTick);
        plugin.saveConfig();
    }

    public Params params() {
        Params p = new Params();
        p.algorithm = algorithm;
        p.autoMaxPower = autoMaxPower;
        p.resistanceFactor = resistanceFactor;
        p.adaptiveRays = adaptiveRays;
        return p;
    }
}
