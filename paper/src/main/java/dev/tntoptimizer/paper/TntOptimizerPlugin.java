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
        if (explosions != null) explosions.flushAll();
    }

    /**
     * Dünyayı DEĞİŞTİRMEDEN, bulunduğun yerde ölçüm: vanilla tarzı hesap ile bizim algoritmalar
     * (süre, dünya okuma sayısı, krater büyüklüğü). Kullanım: /tntopt bench [güç] [tekrar]
     */
    private void bench(Player p, String[] args) {
        float power = 4f;
        int maxRuns = 30;
        try {
            if (args.length > 1) power = Math.max(1f, Math.min(30f, Float.parseFloat(args[1])));
        } catch (NumberFormatException ignored) {
            // varsayılan
        }
        try {
            if (args.length > 2) maxRuns = Math.max(1, Math.min(100, Integer.parseInt(args[2])));
        } catch (NumberFormatException ignored) {
            // varsayılan
        }
        Location l = p.getLocation();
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
            case "bench" -> {
                if (sender instanceof Player pl) bench(pl, args);
                else send(sender, tr(sender, "bench.players_only"), NamedTextColor.RED);
            }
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
        if (args.length == 1) return List.of("gui", "reload", "stats", "debug", "preset", "bench", "lang");
        if (args.length == 2 && args[0].equalsIgnoreCase("preset")) return List.of("vanilla", "balanced", "performance", "lowend");
        if (args.length == 2 && args[0].equalsIgnoreCase("lang")) return List.of("auto", "en", "tr", "de", "es", "ru");
        return List.of();
    }
}
