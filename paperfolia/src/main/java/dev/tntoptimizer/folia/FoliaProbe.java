package dev.tntoptimizer.folia;

import dev.tntoptimizer.core.BlockProbe;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.data.Waterlogged;

/** Folia için dünya erişimi: yalnızca MEVCUT bölgenin sahip olduğu ve yüklü chunk'lar okunur; gerisi sert duvar sayılır. */
final class FoliaProbe implements BlockProbe {

    private static final Material[] MATS = Material.values();
    private static final float[] RES = new float[MATS.length];
    private static final boolean[] KNOWN = new boolean[MATS.length];
    private static final boolean[] WL_KNOWN = new boolean[MATS.length];
    private static final boolean[] WL = new boolean[MATS.length];

    private final World world;
    private final int minY, maxY;
    private int cx = Integer.MIN_VALUE, cz;
    private boolean usable;

    FoliaProbe(World world) {
        this.world = world;
        this.minY = world.getMinHeight();
        this.maxY = world.getMaxHeight();
    }

    private boolean usable(int x, int z) {
        int a = x >> 4, b = z >> 4;
        if (a != cx || b != cz) {
            cx = a;
            cz = b;
            usable = Bukkit.isOwnedByCurrentRegion(world, a, b) && world.isChunkLoaded(a, b);
        }
        return usable;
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
        if (!usable(x, z)) return Float.POSITIVE_INFINITY;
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
        return usable(x, z);
    }

    @Override
    public boolean outside(int x, int y, int z) {
        return y < minY || y >= maxY;
    }

    boolean solid(int x, int y, int z) {
        if (!usable(x, z)) return true;
        return world.getType(x, y, z).isSolid();
    }
}
