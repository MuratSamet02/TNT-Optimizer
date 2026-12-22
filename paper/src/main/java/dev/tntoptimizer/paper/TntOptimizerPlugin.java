package dev.tntoptimizer.paper;

import dev.tntoptimizer.core.Algorithm;
import dev.tntoptimizer.core.CoreStats;
import dev.tntoptimizer.core.CountingProbe;
import dev.tntoptimizer.core.ExplosionCore;
import dev.tntoptimizer.core.I18n;
import dev.tntoptimizer.core.LongSet;
import dev.tntoptimizer.core.Params;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;

public final class TntOptimizerPlugin extends JavaPlugin implements TabExecutor {

    private PaperSettings settings;
    private Explosions explosions;
    private SettingsGui gui;
    private int tickErrors;

    // ---- dil yardımcıları: oyuncuya kendi istemci diliyle ("auto"), konsola sistem diliyle yanıt ----

    private I18n.Lang serverLang() {
        return settings.lang(Locale.getDefault());
    }

    private I18n.Lang langOf(CommandSender s) {
        return settings.lang(s instanceof Player p ? p.locale() : Locale.getDefault());
    }

    private String tr(CommandSender s, String key, Object... args) {
        return I18n.t(langOf(s), key, args);
    }

    private static String num(String fmt, double v) {
        return String.format(Locale.ROOT, fmt, v);
    }

    private static void send(CommandSender to, String text, NamedTextColor color) {
        to.sendMessage(Component.text(text, color));
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        settings = new PaperSettings(this);
        settings.load();
        explosions = new Explosions(settings);
        gui = new SettingsGui(settings, explosions);

        getServer().getPluginManager().registerEvents(explosions, this);
        getServer().getPluginManager().registerEvents(gui, this);
        getServer().getScheduler().runTaskTimer(this, () -> {
            try {
                explosions.tick();
            } catch (Throwable t) {
                if (tickErrors++ < 5) {
                    getLogger().log(java.util.logging.Level.WARNING, I18n.t(serverLang(), "error.tick"), t);
                }
            }
        }, 1L, 1L);

        getServer().getServicesManager().register(dev.tntoptimizer.api.TntOptimizerApi.class,
                new ApiImpl(settings, explosions), this, org.bukkit.plugin.ServicePriority.Normal);

        UpdateChecker updates = new UpdateChecker(this, settings);
        getServer().getPluginManager().registerEvents(updates, this);
        updates.start();

        startMetrics();

        var cmd = getCommand("tntopt");
        if (cmd != null) {
            cmd.setExecutor(this);
            cmd.setTabCompleter(this);
        }
    }

    /** bStats yalnızca bStats'lı derlemede pakettedir; yansımayla başlatıldığı için diğer derlemeler etkilenmez. */
    private void startMetrics() {
        int id = settings.metricsPluginId;
        if (id <= 0) return;
        try {
            Class<?> c = Class.forName("dev.tntoptimizer.shaded.bstats.bukkit.Metrics");
            c.getConstructor(JavaPlugin.class, int.class).newInstance(this, id);
            getLogger().info(I18n.t(serverLang(), "metrics.enabled"));
        } catch (ClassNotFoundException e) {
            getLogger().info(I18n.t(serverLang(), "metrics.absent"));
        } catch (Throwable t) {
            getLogger().warning(I18n.t(serverLang(), "metrics.failed", String.valueOf(t)));
        }
    }

    @Override
    public void onDisable() {
        getServer().getServicesManager().unregisterAll(this);
        if (explosions != null) explosions.flushAll();
    }

    /**
     * Dünyayı DEĞİŞTİRMEDEN, bulunduğun yerde ölçüm: vanilla tarzı hesap ile bizim algoritmalar
     * (süre, dünya okuma sayısı, krater büyüklüğü). Kullanım: /tntopt bench [güç] [tekrar]
     */
    /** /tntopt worlds [mode <whitelist|blacklist> | add <dünya> | remove <dünya>] */
    private void worldsCommand(CommandSender sender, String[] args) {
        String sub = args.length > 1 ? args[1].toLowerCase(Locale.ROOT) : "";
        switch (sub) {
            case "mode" -> {
                if (args.length < 3 || !(args[2].equalsIgnoreCase("whitelist") || args[2].equalsIgnoreCase("blacklist"))) {
                    send(sender, tr(sender, "worlds.usage"), NamedTextColor.RED);
                    return;
                }
                settings.worldsMode = args[2].toLowerCase(Locale.ROOT);
                settings.save();
                send(sender, tr(sender, "worlds.mode_set", settings.worldsMode), NamedTextColor.GREEN);
            }
            case "add", "remove" -> {
                if (args.length < 3) {
                    send(sender, tr(sender, "worlds.usage"), NamedTextColor.RED);
                    return;
                }
                boolean add = sub.equals("add");
                settings.worldsList.removeIf(n -> n.equalsIgnoreCase(args[2]));
                if (add) settings.worldsList.add(args[2]);
                settings.save();
                send(sender, tr(sender, add ? "worlds.added" : "worlds.removed", args[2]), NamedTextColor.GREEN);
            }
            case "" -> {
                send(sender, tr(sender, "worlds.info", settings.worldsMode,
                        settings.worldsList.isEmpty() ? "-" : String.join(", ", settings.worldsList)), NamedTextColor.YELLOW);
                send(sender, tr(sender, "worlds.usage"), NamedTextColor.GRAY);
            }
            default -> send(sender, tr(sender, "worlds.usage"), NamedTextColor.RED);
        }
    }

    private void benchCommand(CommandSender sender, String[] args) {
        Location loc;
        int base;
        if (sender instanceof Player pl) {
            loc = pl.getLocation();
            base = 1;
        } else {
            // konsol: bench <dünya> <x> <y> <z> [güç] [tekrar]
            World w = args.length >= 5 ? org.bukkit.Bukkit.getWorld(args[1]) : null;
            if (args.length < 5) {
                send(sender, tr(sender, "bench.console_usage"), NamedTextColor.RED);
                return;
            }
            try {
                loc = new Location(w, Double.parseDouble(args[2]), Double.parseDouble(args[3]),
                        Double.parseDouble(args[4]));
            } catch (NumberFormatException e) {
                loc = null;
            }
            if (w == null || loc == null) {
                send(sender, tr(sender, "bench.no_world"), NamedTextColor.RED);
                return;
            }
            base = 5;
        }
        float power = 4f;
        int maxRuns = 30;
        try {
            if (args.length > base) power = Math.max(1f, Math.min(30f, Float.parseFloat(args[base])));
        } catch (NumberFormatException ignored) {
            // varsayılan
        }
        try {
            if (args.length > base + 1) maxRuns = Math.max(1, Math.min(100, Integer.parseInt(args[base + 1])));
        } catch (NumberFormatException ignored) {
            // varsayılan
        }
        bench(sender, loc, power, maxRuns);
    }

    private void bench(CommandSender p, Location l, float power, int maxRuns) {
        World w = l.getWorld();
        double cx = l.getX(), cy = l.getY() + 0.5, cz = l.getZ();

        String[] names = {tr(p, "bench.name.vanilla"), "RAY_CACHE", "WAVEFRONT"};
        double[] us = new double[3];
        long[] reads = new long[3];
        int[] blocks = new int[3];
        int[] runs = new int[3];
        for (int a = 0; a < 3; a++) {
            Params prm = new Params();
            prm.adaptiveRays = false;
            prm.algorithm = a == 2 ? Algorithm.WAVEFRONT : Algorithm.RAY_CACHE;
            for (int pass = 0; pass < 2; pass++) { // ilk tur: JIT ısınması (ölçülmez)
                CountingProbe cp = new CountingProbe(new PaperProbe(w, new LongSet()));
                java.util.Random rr = new java.util.Random(42);
                int limit = pass == 0 ? 3 : maxRuns;
                long t0 = System.nanoTime();
                int n = 0, size = 0;
                while (n < limit && System.nanoTime() - t0 < 1_500_000_000L) {
                    LongSet r = a == 0
                            ? ExplosionCore.vanillaBaseline(cp, cx, cy, cz, power, false, rr::nextFloat)
                            : ExplosionCore.compute(cp, cx, cy, cz, power, false, rr::nextFloat, prm);
                    size = r.size();
                    n++;
                }
                if (pass == 1) {
                    us[a] = (System.nanoTime() - t0) / 1000.0 / Math.max(1, n);
                    reads[a] = cp.reads / Math.max(1, n);
                    blocks[a] = size;
                    runs[a] = n;
                }
            }
        }
        send(p, tr(p, "bench.header", num("%.1f", power), runs[1]), NamedTextColor.GOLD);
        for (int a = 0; a < 3; a++) {
            send(p, tr(p, "bench.row", String.format(Locale.ROOT, "%-13s", names[a]),
                    num("%8.0f", us[a]), String.format(Locale.ROOT, "%8d", reads[a]),
                    String.format(Locale.ROOT, "%6d", blocks[a])), NamedTextColor.YELLOW);
        }
        double v = Math.max(1.0, us[0]);
        send(p, tr(p, "bench.speed",
                num("%.1f", v / Math.max(1.0, us[1])), num("%.1f", v / Math.max(1.0, us[2])),
                num("%.1f", reads[0] / (double) Math.max(1, reads[1])),
                num("%.1f", reads[0] / (double) Math.max(1, reads[2]))), NamedTextColor.GREEN);
        send(p, tr(p, "bench.crater",
                num("%.0f", blocks[1] * 100.0 / Math.max(1, blocks[0])),
                num("%.0f", blocks[2] * 100.0 / Math.max(1, blocks[0]))), NamedTextColor.AQUA);
        send(p, tr(p, "bench.tip"), NamedTextColor.GRAY);
        if (!(p instanceof Player)) {
            // makine okunur satır (CI): teknik çıktı, çevrilmez
            send(p, String.format(Locale.ROOT,
                    "BENCH_RESULT vanilla_us=%.0f fast_us=%.0f wave_us=%.0f vanilla_reads=%d fast_reads=%d wave_reads=%d"
                            + " vanilla_blocks=%d fast_blocks=%d wave_blocks=%d",
                    us[0], us[1], us[2], reads[0], reads[1], reads[2], blocks[0], blocks[1], blocks[2]),
                    NamedTextColor.GRAY);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String sub = args.length == 0 ? "gui" : args[0].toLowerCase();
        switch (sub) {
            case "reload" -> {
                settings.load();
                send(sender, tr(sender, "reload.done"), NamedTextColor.GREEN);
            }
            case "stats" -> send(sender, tr(sender, "stats.line",
                    explosions.fastCount, explosions.groupedCount, explosions.mergedCount,
                    explosions.deferredCount, explosions.removedBlocks, Math.round(explosions.scale() * 100)),
                    NamedTextColor.AQUA);
            case "bench" -> benchCommand(sender, args);
            case "preset" -> {
                if (args.length < 2 || !settings.applyPreset(args[1])) {
                    send(sender, tr(sender, "preset.usage"), NamedTextColor.RED);
                } else {
                    settings.save();
                    send(sender, tr(sender, "preset.applied", args[1].toLowerCase()), NamedTextColor.GREEN);
                }
            }
            case "lang" -> {
                if (args.length < 2 || !I18n.isValidSetting(args[1])) {
                    send(sender, tr(sender, "lang.usage"), NamedTextColor.RED);
                } else {
                    settings.language = args[1].toLowerCase();
                    settings.save();
                    send(sender, tr(sender, "lang.set", settings.languageLabel(langOf(sender))), NamedTextColor.GREEN);
                }
            }
            case "worlds" -> worldsCommand(sender, args);
            case "debug" -> {
                send(sender, tr(sender, "debug.tick", num("%.2f", explosions.lastTickMs),
                        num("%.2f", explosions.maxTickMs), num("%.2f", explosions.maxRunMs)), NamedTextColor.YELLOW);
                send(sender, tr(sender, "debug.queues", explosions.queueSize(), explosions.groupQueueSize(),
                        explosions.deferredSize(), explosions.trackedTnt(),
                        Math.round(explosions.scale() * 100), num("%.1f", explosions.tps())), NamedTextColor.YELLOW);
                if (args.length > 1 && args[1].equalsIgnoreCase("reset")) {
                    explosions.resetStats();
                    send(sender, tr(sender, "debug.reset"), NamedTextColor.GREEN);
                }
            }
            default -> {
                if (sender instanceof Player p) gui.open(p);
                else send(sender, tr(sender, "menu.players_only"), NamedTextColor.RED);
            }
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return List.of("gui", "reload", "stats", "debug", "preset", "bench", "lang", "worlds");
        if (args.length == 2 && args[0].equalsIgnoreCase("preset")) return List.of("vanilla", "balanced", "performance", "lowend");
        if (args.length == 2 && args[0].equalsIgnoreCase("worlds")) return List.of("mode", "add", "remove");
        if (args.length == 3 && args[0].equalsIgnoreCase("worlds")) {
            if (args[1].equalsIgnoreCase("mode")) return List.of("whitelist", "blacklist");
            if (args[1].equalsIgnoreCase("add")) return org.bukkit.Bukkit.getWorlds().stream().map(org.bukkit.World::getName).toList();
            if (args[1].equalsIgnoreCase("remove")) return settings.worldsList;
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("lang")) return List.of("auto", "en", "tr", "de", "es", "ru");
        return List.of();
    }
}
