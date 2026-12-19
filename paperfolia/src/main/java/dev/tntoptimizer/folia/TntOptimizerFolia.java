package dev.tntoptimizer.folia;

import dev.tntoptimizer.core.CoreStats;
import dev.tntoptimizer.core.I18n;
import dev.tntoptimizer.paper.PaperSettings;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;

/** TNT Optimizer — Folia (experimental, reduced): commands + config; no GUI, grouping, merging or adaptation. */
public final class TntOptimizerFolia extends JavaPlugin implements TabExecutor {

    private PaperSettings settings;
    private FoliaExplosions engine;

    private I18n.Lang langOf(CommandSender s) {
        return settings.lang(s instanceof Player p ? p.locale() : Locale.getDefault());
    }

    private String tr(CommandSender s, String key, Object... args) {
        return I18n.t(langOf(s), key, args);
    }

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
        getLogger().info(I18n.t(settings.lang(Locale.getDefault()), "folia.notice"));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String sub = args.length == 0 ? "stats" : args[0].toLowerCase();
        switch (sub) {
            case "reload" -> {
                settings.load();
                sender.sendMessage(Component.text(tr(sender, "reload.done"), NamedTextColor.GREEN));
            }
            case "preset" -> {
                if (args.length < 2 || !settings.applyPreset(args[1])) {
                    sender.sendMessage(Component.text(tr(sender, "preset.usage"), NamedTextColor.RED));
                } else {
                    settings.save();
                    sender.sendMessage(Component.text(tr(sender, "preset.applied", args[1].toLowerCase()), NamedTextColor.GREEN));
                }
            }
            case "lang" -> {
                if (args.length < 2 || !I18n.isValidSetting(args[1])) {
                    sender.sendMessage(Component.text(tr(sender, "lang.usage"), NamedTextColor.RED));
                } else {
                    settings.language = args[1].toLowerCase();
                    settings.save();
                    sender.sendMessage(Component.text(tr(sender, "lang.set", settings.languageLabel(langOf(sender))), NamedTextColor.GREEN));
                }
            }
            default -> sender.sendMessage(Component.text(tr(sender, "folia.stats", engine.fastCount.get(),
                    engine.removedBlocks.get(), String.format(Locale.ROOT, "%.0f", CoreStats.avgMicros())), NamedTextColor.AQUA));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return List.of("reload", "stats", "preset", "lang");
        if (args.length == 2 && args[0].equalsIgnoreCase("preset")) return List.of("vanilla", "balanced", "performance", "lowend");
        if (args.length == 2 && args[0].equalsIgnoreCase("lang")) return List.of("auto", "en", "tr", "de", "es", "ru");
        return List.of();
    }
}
