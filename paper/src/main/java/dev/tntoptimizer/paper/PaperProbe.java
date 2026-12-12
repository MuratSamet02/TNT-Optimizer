package dev.tntoptimizer.paper;

import dev.tntoptimizer.core.BlockProbe;
import dev.tntoptimizer.core.ExplosionCore;
import dev.tntoptimizer.core.LongSet;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.data.Waterlogged;

/** Paper dünyasını çekirdeğe bağlar. Yüklenmemiş chunk'lar asla yüklenmez (sert duvar sayılır). */
final class PaperProbe implements BlockProbe {

    private static final Material[] MATS = Material.values();
    private static final float[] RES = new float[MATS.length];
    private static final boolean[] KNOWN = new boolean[MATS.length];

    private static final boolean[] WL_KNOWN = new boolean[MATS.length];
    private static final boolean[] WL = new boolean[MATS.length];

    private final World world;
    private final LongSet overlay;
    private final int minY, maxY;
    private int cx = Integer.MIN_VALUE, cz;
    private boolean loaded;

    PaperProbe(World world, LongSet overlay) {
        this.world = world;
        this.overlay = overlay;
        this.minY = world.getMinHeight();
        this.maxY = world.getMaxHeight();
    }

    private boolean chunkLoaded(int x, int z) {
        int a = x >> 4, b = z >> 4;
        if (a != cx || b != cz) {
            cx = a;
            cz = b;
            loaded = world.isChunkLoaded(a, b);
        }
        return loaded;
    }

    private static float res(Material m) {
        int o = m.ordinal();
        if (!KNOWN[o]) {
            float r;
            try {
                if (m.isAir()) r = Float.NaN;
                else if (!m.isBlock()) r = 0f;
                else r = m.getBlastResistance();
            } catch (Throwable t) {
                r = 0f;
            }
            RES[o] = r;
            KNOWN[o] = true;
        }
        return RES[o];
    }

    /** Vanilla: bloktaki akışkan (su) direnci 100'dür; blok ve akışkandan büyüğü alınır. */
    private static boolean waterloggable(Material m) {
        int o = m.ordinal();
        if (!WL_KNOWN[o]) {
            boolean w;
            try {
                w = m.isBlock() && m.createBlockData() instanceof Waterlogged;
            } catch (Throwable t) {
                w = false;
            }
            WL[o] = w;
            WL_KNOWN[o] = true;
        }
        return WL[o];
    }

    private static boolean alwaysWater(Material m) {
        return m == Material.SEAGRASS || m == Material.TALL_SEAGRASS || m == Material.KELP
                || m == Material.KELP_PLANT || m == Material.BUBBLE_COLUMN;
    }

    @Override
    public float resistance(int x, int y, int z) {
        if (!chunkLoaded(x, z)) return Float.POSITIVE_INFINITY;
        if (!overlay.isEmpty() && overlay.contains(ExplosionCore.pack(x, y, z))) return Float.NaN;
        Material m = world.getType(x, y, z);
        float r = res(m);
        if (alwaysWater(m)) return Math.max(r, 100f);
        if (waterloggable(m) && world.getBlockData(x, y, z) instanceof Waterlogged wl && wl.isWaterlogged()) {
            return Math.max(r, 100f);
        }
        return r;
    }

    @Override
    public boolean destroyable(int x, int y, int z, float remaining) {
        return chunkLoaded(x, z);
    }

    @Override
    public boolean outside(int x, int y, int z) {
        return y < minY || y >= maxY;
    }

    /** Işın/görüş kontrolü için: katı blok mu? */
    boolean solid(int x, int y, int z) {
        if (!chunkLoaded(x, z)) return true;
        if (!overlay.isEmpty() && overlay.contains(ExplosionCore.pack(x, y, z))) return false;
        return world.getType(x, y, z).isSolid();
    }
}
