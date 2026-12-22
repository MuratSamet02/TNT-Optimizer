package dev.tntoptimizer.paper;

import dev.tntoptimizer.core.Algorithm;
import dev.tntoptimizer.core.I18n;
import dev.tntoptimizer.core.Params;
import org.bukkit.configuration.file.FileConfiguration;

public final class PaperSettings {

    private final org.bukkit.plugin.java.JavaPlugin plugin;

    public boolean enabled;
    public boolean tntOnly;
    public boolean engine;
    public Algorithm algorithm;
    public float autoMaxPower;
    public float resistanceFactor;
    public boolean adaptiveRays;
    public boolean adaptive;
    public boolean denseGrouping;
    public int denseThreshold;
    public float groupCell;
    public boolean mergeTnt;
    public int mergeMin;
    public int blocksPerTick;
    public int dropPercent;
    public boolean mergeDrops;
    public boolean fire;
    public boolean damageEntities;
    public boolean respectGamerules;
    public boolean updateCheck;
    public String updateRepo = "";
    public int explosionsPerTick;
    public int effectsPerTick;
    public int tickBudgetMs;
    public float maxVelocity;
    public int metricsPluginId;
    public String language = "auto";
    /** "blacklist": listedeki dünyalar muaf; "whitelist": yalnızca listedeki dünyalar optimize edilir. */
    public String worldsMode = "blacklist";
    public java.util.List<String> worldsList = new java.util.ArrayList<>();

    public PaperSettings(org.bukkit.plugin.java.JavaPlugin plugin) {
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
        adaptive = c.getBoolean("adaptive", true);
        denseGrouping = c.getBoolean("dense-grouping", true);
        denseThreshold = Math.max(1, Math.min(500, c.getInt("dense-threshold", 12)));
        groupCell = (float) Math.max(0.5, Math.min(6.0, c.getDouble("group-cell", 1.5)));
        mergeTnt = c.getBoolean("merge-tnt", true);
        mergeMin = Math.max(2, c.getInt("merge-min", 24));
        blocksPerTick = Math.max(500, c.getInt("blocks-per-tick", 20000));
        dropPercent = Math.max(0, Math.min(100, c.getInt("drop-percent", 100)));
        mergeDrops = c.getBoolean("merge-drops", true);
        fire = c.getBoolean("fire", false);
        damageEntities = c.getBoolean("damage-entities", true);
        respectGamerules = c.getBoolean("respect-gamerules", true);
        updateCheck = c.getBoolean("update-check.enabled", false);
        updateRepo = c.getString("update-check.repo", "").trim();
        explosionsPerTick = Math.max(0, c.getInt("explosions-per-tick", 0));
        effectsPerTick = Math.max(0, c.getInt("effects-per-tick", 6));
        tickBudgetMs = Math.max(2, Math.min(40, c.getInt("tick-time-budget-ms", 12)));
        maxVelocity = (float) Math.max(0.0, c.getDouble("max-velocity", 10.0));
        metricsPluginId = Math.max(0, c.getInt("metrics-plugin-id", 0));
        String lg = c.getString("language", "auto");
        language = I18n.isValidSetting(lg) ? lg.toLowerCase() : "auto";
        worldsMode = "whitelist".equalsIgnoreCase(c.getString("worlds.mode", "blacklist")) ? "whitelist" : "blacklist";
        worldsList = new java.util.ArrayList<>(c.getStringList("worlds.list"));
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
        c.set("adaptive", adaptive);
        c.set("dense-grouping", denseGrouping);
        c.set("dense-threshold", denseThreshold);
        c.set("group-cell", groupCell);
        c.set("merge-tnt", mergeTnt);
        c.set("merge-min", mergeMin);
        c.set("blocks-per-tick", blocksPerTick);
        c.set("drop-percent", dropPercent);
        c.set("merge-drops", mergeDrops);
        c.set("fire", fire);
        c.set("damage-entities", damageEntities);
        c.set("respect-gamerules", respectGamerules);
        c.set("update-check.enabled", updateCheck);
        c.set("update-check.repo", updateRepo);
        c.set("explosions-per-tick", explosionsPerTick);
        c.set("effects-per-tick", effectsPerTick);
        c.set("tick-time-budget-ms", tickBudgetMs);
        c.set("max-velocity", maxVelocity);
        c.set("metrics-plugin-id", metricsPluginId);
        c.set("language", language);
        c.set("worlds.mode", worldsMode);
        c.set("worlds.list", worldsList);
        plugin.saveConfig();
    }

    /** @return ön ayar tanınırsa true. Kaydetmek çağıranın işidir. */
    public boolean applyPreset(String name) {
        switch (name.toLowerCase()) {
            case "vanilla" -> { // birebir vanilla krateri, gruplama yok
                algorithm = Algorithm.RAY_CACHE; adaptive = false; denseGrouping = false;
                mergeTnt = true; blocksPerTick = 20000; tickBudgetMs = 12; effectsPerTick = 6;
            }
            case "balanced" -> {
                algorithm = Algorithm.AUTO; autoMaxPower = 5f; adaptive = true; denseGrouping = true;
                denseThreshold = 12; groupCell = 1.5f; mergeTnt = true; mergeMin = 24;
                blocksPerTick = 20000; tickBudgetMs = 12; effectsPerTick = 6;
            }
            case "performance" -> {
                algorithm = Algorithm.AUTO; autoMaxPower = 8f; adaptive = true; denseGrouping = true;
                denseThreshold = 6; groupCell = 2.5f; mergeTnt = true; mergeMin = 16;
                blocksPerTick = 15000; tickBudgetMs = 10; effectsPerTick = 3;
            }
            case "lowend" -> {
                algorithm = Algorithm.WAVEFRONT; autoMaxPower = 8f; adaptive = true; denseGrouping = true;
                denseThreshold = 3; groupCell = 3.0f; mergeTnt = true; mergeMin = 8;
                blocksPerTick = 8000; tickBudgetMs = 8; effectsPerTick = 2;
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    /** Bu dünyada motor çalışsın mı? (worlds.mode / worlds.list) */
    public boolean worldActive(org.bukkit.World w) {
        if (w == null) return true;
        boolean listed = false;
        for (String n : worldsList) {
            if (n.equalsIgnoreCase(w.getName())) {
                listed = true;
                break;
            }
        }
        return worldsMode.equals("whitelist") == listed;
    }

    /** "auto" ise verilen yerel ayara (oyuncu/sistem), değilse sabit dile göre. */
    public I18n.Lang lang(java.util.Locale locale) {
        return I18n.resolve(language, locale);
    }

    public String languageLabel(I18n.Lang viewer) {
        return language.equals("auto") ? I18n.t(viewer, "lang.auto") : I18n.Lang.byCode(language, I18n.Lang.EN).nativeName;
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
