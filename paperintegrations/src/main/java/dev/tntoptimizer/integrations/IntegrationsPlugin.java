package dev.tntoptimizer.integrations;

import dev.tntoptimizer.api.TntOptimizerApi;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.function.Predicate;

/**
 * TNT Optimizer için isteğe bağlı entegrasyonlar. PlaceholderAPI ve WorldGuard yalnızca yüklüyse
 * kullanılır; ilgili sınıflar o zamana kadar yüklenmediği için eksik eklenti hata vermez.
 */
public final class IntegrationsPlugin extends JavaPlugin {

    private TntOptimizerApi api;
    private Predicate<Location> wgExemption;
    private boolean wgFlag;

    @Override
    public void onLoad() {
        // WorldGuard bayrakları, WG etkinleşmeden önce (yükleme aşamasında) kaydedilmelidir.
        if (Bukkit.getPluginManager().getPlugin("WorldGuard") != null) {
            try {
                wgFlag = WorldGuardHook.registerFlag();
            } catch (Throwable t) {
                getLogger().warning("WorldGuard flag could not be registered: " + t);
            }
        }
    }

    @Override
    public void onEnable() {
        api = Bukkit.getServicesManager().load(TntOptimizerApi.class);
        if (api == null) {
            getLogger().warning("TNTOptimizer API not found; disabling.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            try {
                new PapiExpansion(api, getPluginMeta().getVersion()).register();
                getLogger().info("PlaceholderAPI placeholders registered (%tntopt_...%).");
            } catch (Throwable t) {
                getLogger().warning("PlaceholderAPI expansion failed: " + t);
            }
        }
        if (wgFlag) {
            wgExemption = WorldGuardHook::denied;
            api.addExemption(wgExemption);
            getLogger().info("WorldGuard flag 'tnt-optimizer' active (deny = vanilla explosions in that region).");
        }
    }

    @Override
    public void onDisable() {
        if (api != null && wgExemption != null) api.removeExemption(wgExemption);
    }
}
