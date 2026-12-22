package dev.tntoptimizer.paper;

import dev.tntoptimizer.api.TntOptimizerApi;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.function.Predicate;

/** {@link TntOptimizerApi} gerçeklemesi; ServicesManager'a eklenti kaydeder. */
final class ApiImpl implements TntOptimizerApi {

    private final PaperSettings s;
    private final Explosions e;

    ApiImpl(PaperSettings s, Explosions e) {
        this.s = s;
        this.e = e;
    }

    @Override
    public float getScale() {
        return e.scale();
    }

    @Override
    public double getTps() {
        return e.tps();
    }

    @Override
    public boolean isActive(World world) {
        return s.enabled && s.worldActive(world);
    }

    @Override
    public Stats getStats() {
        return new Stats(e.fastCount, e.groupedCount, e.mergedCount, e.deferredCount, e.removedBlocks,
                e.queueSize(), e.groupQueueSize(), e.deferredSize(), e.trackedTnt());
    }

    @Override
    public void addExemption(Predicate<Location> exempt) {
        e.exemptions.addIfAbsent(exempt);
    }

    @Override
    public void removeExemption(Predicate<Location> exempt) {
        e.exemptions.remove(exempt);
    }
}
