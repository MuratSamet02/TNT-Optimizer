package dev.tntoptimizer.folia;

import dev.tntoptimizer.core.CoreStats;
import dev.tntoptimizer.paper.PaperSettings;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

/** TNT Optimizer — Folia (deneysel, sade): komutlar ve config; GUI, gruplama, birleştirme, otomatik uyum yok. */
public final class TntOptimizerFolia extends JavaPlugin implements TabExecutor {

    private PaperSettings settings;
    private FoliaExplosions engine;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        settings = new PaperSettings(this);
        settings.load();
        engine = new FoliaExplosions(this, settings);
        getServer().getPluginManager().registerEvents(engine, this);
        Bukkit.getGlobalRegionScheduler().runAtFixedRate(this, t -> engine.resetEffects(), 1L, 1L);

        var cmd = getCommand("tntopt");
        if (cmd != null) {
            cmd.setExecutor(this);
            cmd.setTabCompleter(this);
        }
        getLogger().info("Folia modu (deneysel): gruplama, birleştirme, otomatik uyum ve GUI devre dışı.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String sub = args.length == 0 ? "stats" : args[0].toLowerCase();
        switch (sub) {
            case "reload" -> {
                settings.load();
                sender.sendMessage(Component.text("Ayarlar yeniden yüklendi.", NamedTextColor.GREEN));
            }
            case "preset" -> {
                if (args.length < 2 || !settings.applyPreset(args[1])) {
                    sender.sendMessage(Component.text("Kullanım: /tntopt preset <vanilla|balanced|performance|lowend>", NamedTextColor.RED));
                } else {
                    settings.save();
                    sender.sendMessage(Component.text("Ön ayar uygulandı: " + args[1].toLowerCase(), NamedTextColor.GREEN));
                }
            }
            default -> sender.sendMessage(Component.text(
                    "Folia motoru: " + engine.fastCount.get() + " patlama | kaldırılan blok: " + engine.removedBlocks.get()
                            + " | ort. hesap: " + String.format("%.0f", CoreStats.avgMicros()) + " µs", NamedTextColor.AQUA));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return List.of("reload", "stats", "preset");
        if (args.length == 2 && args[0].equalsIgnoreCase("preset")) return List.of("vanilla", "balanced", "performance", "lowend");
        return List.of();
    }
}
