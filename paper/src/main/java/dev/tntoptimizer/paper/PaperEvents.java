package dev.tntoptimizer.paper;

import org.bukkit.ExplosionResult;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.event.entity.EntityExplodeEvent;

import java.lang.reflect.Constructor;
import java.util.List;

/** EntityExplodeEvent oluşturucusu API sürümüne göre değişebildiği için yansıma ile bulunur. */
public final class PaperEvents {

    private PaperEvents() {}

    public static EntityExplodeEvent explode(Entity what, Location loc, List<Block> blocks, float yield) {
        try {
            for (Constructor<?> c : EntityExplodeEvent.class.getConstructors()) {
                Class<?>[] t = c.getParameterTypes();
                if (t.length == 5 && t[4] == ExplosionResult.class) {
                    return (EntityExplodeEvent) c.newInstance(what, loc, blocks, yield, ExplosionResult.DESTROY);
                }
            }
            for (Constructor<?> c : EntityExplodeEvent.class.getConstructors()) {
                if (c.getParameterCount() == 4) {
                    return (EntityExplodeEvent) c.newInstance(what, loc, blocks, yield);
                }
            }
        } catch (Throwable ignored) {
            // olay oluşturulamazsa patlama olaysız devam eder
        }
        return null;
    }
}
