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

    @Override
    public void onEnable() {
        saveDefaultConfig();
        settings = new PaperSettings(this);
        settings.load();
        explosions = new Explosions(settings);
        gui = new SettingsGui(settings, explosions);

        getServer().getPluginManager().registerEvents(explosions, this);
        getServer().getPluginManager().registerEvents(gui, this);
        getServer().getScheduler().runTaskTimer(this, explosions::tick, 1L, 1L);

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
                    "Hızlı motor: " + explosions.fastCount + " | Ertelenen: " + explosions.deferredCount
                            + " | Kaldırılan blok: " + explosions.removedBlocks
                            + " | Ort. hesap: " + String.format("%.0f", CoreStats.avgMicros()) + " µs",
                    NamedTextColor.AQUA));
            default -> {
                if (sender instanceof Player p) gui.open(p);
                else sender.sendMessage(Component.text("Menü sadece oyunculara açılır.", NamedTextColor.RED));
            }
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        return args.length == 1 ? List.of("gui", "reload", "stats") : List.of();
    }
}
