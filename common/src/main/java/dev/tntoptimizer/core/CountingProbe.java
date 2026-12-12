package dev.tntoptimizer.core;

/** Dünya okuma sayısını sayan sarmalayıcı (bench için). */
public final class CountingProbe implements BlockProbe {
    private final BlockProbe base;
    public long reads;

    public CountingProbe(BlockProbe base) {
        this.base = base;
    }

    @Override
    public float resistance(int x, int y, int z) {
        reads++;
        return base.resistance(x, y, z);
    }

    @Override
    public boolean destroyable(int x, int y, int z, float remaining) {
        return base.destroyable(x, y, z, remaining);
    }

    @Override
    public boolean outside(int x, int y, int z) {
        return base.outside(x, y, z);
    }
}
