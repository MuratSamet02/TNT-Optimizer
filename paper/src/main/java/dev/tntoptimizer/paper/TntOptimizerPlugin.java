package dev.tntoptimizer.paper;

import dev.tntoptimizer.core.Algorithm;
import dev.tntoptimizer.core.CoreStats;
import dev.tntoptimizer.core.CountingProbe;
import dev.tntoptimizer.core.ExplosionCore;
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

public final class TntOptimizerPlugin extends JavaPlugin implements TabExecutor {

    private PaperSettings settings;
    private Explosions explosions;
    private SettingsGui gui;
    private int tickErrors;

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
                if (tickErrors++ < 5) getLogger().log(java.util.logging.Level.WARNING, "tick hatası (bildirin)", t);
            }
        }, 1L, 1L);

        var cmd = getCommand("tntopt");
        if (cmd != null) {
            cmd.setExecutor(this);
            cmd.setTabCompleter(this);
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

        String[] names = {"Vanilla tarzı", "RAY_CACHE   ", "WAVEFRONT   "};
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
        p.sendMessage(Component.text(String.format(
                "[TNTOpt bench] güç %.1f, konumun (okuma-yalnız, dünya değişmedi) — %d tekrar", power, runs[1]),
                NamedTextColor.GOLD));
        for (int a = 0; a < 3; a++) {
            p.sendMessage(Component.text(String.format("%s  %8.0f µs | %8d okuma | %6d blok",
                    names[a], us[a], reads[a], blocks[a]), NamedTextColor.YELLOW));
        }
        double v = Math.max(1.0, us[0]);
        p.sendMessage(Component.text(String.format(
                "Hız (süre): RAY_CACHE ×%.1f, WAVEFRONT ×%.1f  |  Okuma azalması: ×%.1f / ×%.1f",
                v / Math.max(1.0, us[1]), v / Math.max(1.0, us[2]),
                reads[0] / (double) Math.max(1, reads[1]), reads[0] / (double) Math.max(1, reads[2])),
                NamedTextColor.GREEN));
        p.sendMessage(Component.text(String.format(
                "Krater (vanilla = %%100): RAY_CACHE %%%.0f, WAVEFRONT %%%.0f   (güç > 24'te WAVEFRONT ışına döner)",
                blocks[1] * 100.0 / Math.max(1, blocks[0]), blocks[2] * 100.0 / Math.max(1, blocks[0])),
                NamedTextColor.AQUA));
        p.sendMessage(Component.text("İpucu: ilk çalıştırmada JIT yüzünden sonuçlar biraz kötü çıkabilir; komutu 2 kez çalıştır.",
                NamedTextColor.GRAY));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String sub = args.length == 0 ? "gui" : args[0].toLowerCase();
        switch (sub) {
            case "reload" -> {
                settings.load();
                sender.sendMessage(Component.text("Ayarlar yeniden yüklendi.", NamedTextColor.GREEN));
            }
            case "stats" -> sender.sendMessage(Component.text(
                    "Hızlı motor: " + explosions.fastCount + " | Gruplanan: " + explosions.groupedCount
                            + " | Birleşen TNT: " + explosions.mergedCount
                            + " | Ertelenen: " + explosions.deferredCount
                            + " | Kaldırılan blok: " + explosions.removedBlocks
                            + " | Ölçek: %" + Math.round(explosions.scale() * 100)
                            + " | Ort. hesap: " + String.format("%.0f", CoreStats.avgMicros()) + " µs",
                    NamedTextColor.AQUA));
            case "bench" -> {
                if (sender instanceof Player pl) bench(pl, args);
                else sender.sendMessage(Component.text("Bench sadece oyunculara açılır (konumunu kullanır).", NamedTextColor.RED));
            }
            case "preset" -> {
                if (args.length < 2 || !settings.applyPreset(args[1])) {
                    sender.sendMessage(Component.text("Kullanım: /tntopt preset <vanilla|balanced|performance|lowend>",
                            NamedTextColor.RED));
                } else {
                    settings.save();
                    sender.sendMessage(Component.text("Ön ayar uygulandı: " + args[1].toLowerCase(), NamedTextColor.GREEN));
                }
            }
            case "debug" -> {
                sender.sendMessage(Component.text(String.format(
                        "[TNTOpt debug] tick: son %.2f ms | en yüksek %.2f ms | tek patlama en yüksek %.2f ms",
                        explosions.lastTickMs, explosions.maxTickMs, explosions.maxRunMs), NamedTextColor.YELLOW));
                sender.sendMessage(Component.text(String.format(
                        "[TNTOpt debug] kuyruk: blok grubu %d | gruplanan %d | ertelenen %d | takipteki TNT %d | uyum %%%d | TPS≈%.1f",
                        explosions.queueSize(), explosions.groupQueueSize(), explosions.deferredSize(),
                        explosions.trackedTnt(), Math.round(explosions.scale() * 100), explosions.tps()), NamedTextColor.YELLOW));
                if (args.length > 1 && args[1].equalsIgnoreCase("reset")) {
                    explosions.resetStats();
                    sender.sendMessage(Component.text("Sayaçlar sıfırlandı.", NamedTextColor.GREEN));
                }
            }
            default -> {
                if (sender instanceof Player p) gui.open(p);
                else sender.sendMessage(Component.text("Menü sadece oyunculara açılır.", NamedTextColor.RED));
            }
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return List.of("gui", "reload", "stats", "debug", "preset", "bench");
        if (args.length == 2 && args[0].equalsIgnoreCase("preset")) return List.of("vanilla", "balanced", "performance", "lowend");
        return List.of();
    }
}
