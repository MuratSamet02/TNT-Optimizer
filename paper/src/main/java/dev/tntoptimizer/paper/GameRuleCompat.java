package dev.tntoptimizer.paper;

import org.bukkit.World;

import java.lang.reflect.Method;

/**
 * Oyun kurallarını sürüm-güvenli okur (yansıma). 26.1+: {@code org.bukkit.GameRules.BLOCK_DROPS};
 * eski: {@code GameRule.DO_TILE_DROPS}. Kural/yöntem bulunamazsa vanilla varsayılanı döner.
 */
final class GameRuleCompat {

    private static final Method GET;
    private static final Object BLOCK_DROPS;
    private static final Object TNT_DECAY;

    static {
        Method get = null;
        Object drops = null;
        Object decay = null;
        try {
            Class<?> gr = Class.forName("org.bukkit.GameRule");
            get = World.class.getMethod("getGameRuleValue", gr);
            drops = find("BLOCK_DROPS", "DO_TILE_DROPS");
            decay = find("TNT_EXPLOSION_DROP_DECAY");
        } catch (Throwable ignored) {
            // API bu sürümde farklı: varsayılanlara dönülür
        }
        GET = get;
        BLOCK_DROPS = drops;
        TNT_DECAY = decay;
    }

    private GameRuleCompat() {}

    private static Object find(String... names) {
        for (String holder : new String[]{"org.bukkit.GameRules", "org.bukkit.GameRule"}) {
            for (String n : names) {
                try {
                    Object v = Class.forName(holder).getField(n).get(null);
                    if (v != null) return v;
                } catch (Throwable ignored) {
                    // sıradaki aday
                }
            }
        }
        return null;
    }

    private static boolean value(World w, Object rule, boolean def) {
        if (rule == null || GET == null) return def;
        try {
            return GET.invoke(w, rule) instanceof Boolean b ? b : def;
        } catch (Throwable t) {
            return def;
        }
    }

    /** Bloklar düşürme versin mi (doTileDrops / blockDrops). Varsayılan true. */
    static boolean blockDrops(World w) {
        return value(w, BLOCK_DROPS, true);
    }

    /** TNT patlamasında düşme şansı 1/güç olsun mu (tntExplosionDropDecay). Varsayılan false. */
    static boolean tntDropDecay(World w) {
        return value(w, TNT_DECAY, false);
    }
}
