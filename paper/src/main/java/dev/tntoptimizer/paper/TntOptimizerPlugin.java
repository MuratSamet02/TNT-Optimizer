package dev.tntoptimizer.paper;

import dev.tntoptimizer.core.CoreStats;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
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
        if (args.length == 1) return List.of("gui", "reload", "stats", "debug", "preset");
        if (args.length == 2 && args[0].equalsIgnoreCase("preset")) return List.of("vanilla", "balanced", "performance", "lowend");
        return List.of();
    }
}
