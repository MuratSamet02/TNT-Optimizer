package dev.tntoptimizer.integrations;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.flags.Flag;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.flags.registry.FlagConflictException;
import com.sk89q.worldguard.protection.flags.registry.FlagRegistry;
import com.sk89q.worldguard.protection.regions.RegionContainer;
import com.sk89q.worldguard.protection.regions.RegionQuery;
import org.bukkit.Location;

/**
 * WorldGuard bölge bayrağı {@code tnt-optimizer}: {@code deny} = o bölgedeki TNT patlamaları vanilla yolundan gider
 * (birleştirme/gruplama/hızlı motor yok). Ayarsız veya {@code allow} = optimize edilir. WG'nin kendi
 * koruma bayrakları (tnt, block-break vb.) {@code EntityExplodeEvent} üzerinden zaten uygulanmaya devam eder.
 */
final class WorldGuardHook {

    private static StateFlag flag;

    private WorldGuardHook() {}

    static boolean registerFlag() {
        FlagRegistry reg = WorldGuard.getInstance().getFlagRegistry();
        try {
            StateFlag f = new StateFlag("tnt-optimizer", true);
            reg.register(f);
            flag = f;
        } catch (FlagConflictException e) {
            Flag<?> existing = reg.get("tnt-optimizer");
            if (existing instanceof StateFlag sf) flag = sf;
        }
        return flag != null;
    }

    /** Bu konumda bayrak DENY mi? */
    static boolean denied(Location loc) {
        if (flag == null || loc == null || loc.getWorld() == null) return false;
        RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
        RegionQuery query = container.createQuery();
        return query.queryState(BukkitAdapter.adapt(loc), null, flag) == StateFlag.State.DENY;
    }
}
