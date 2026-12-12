package dev.tntoptimizer.fabric;

import dev.tntoptimizer.core.AdaptiveController;
import dev.tntoptimizer.core.Algorithm;
import dev.tntoptimizer.core.BlockProbe;
import dev.tntoptimizer.core.ExplosionCore;
import dev.tntoptimizer.core.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Optional;

/** ServerExplosion.calculateExplodedPositions() yerine geçen hızlı hesaplama. */
public final class ExplosionHook {

    private static boolean failed;

    private static final AdaptiveController CONTROLLER = new AdaptiveController(0.15f);
    private static long lastGameTime = -1;
    private static long lastNanos;

    public static float scale() {
        return CONTROLLER.scale();
    }

    public static int scalePercent() {
        return Math.round(CONTROLLER.scale() * 100f);
    }

    /** Patlama olan tick'lerde gerçek tick süresini ölçer (ek API gerektirmez). */
    private static void observe(ServerLevel level) {
        long gt = level.getGameTime();
        if (gt == lastGameTime) return;
        long now = System.nanoTime();
        if (lastGameTime >= 0) {
            long dt = gt - lastGameTime;
            if (dt > 0 && dt <= 4) CONTROLLER.onTickInterval((now - lastNanos) / 1e6 / dt);
        }
        lastGameTime = gt;
        lastNanos = now;
    }

    private ExplosionHook() {}

    /** @return konum listesi; null ise vanilla çalışsın. */
    public static List<BlockPos> compute(Explosion self, ServerLevel level, Vec3 c, float radius,
                                         ExplosionDamageCalculator calc, Entity source, boolean fire) {
        if (failed || !TntConfig.enabled || TntConfig.algorithm == Algorithm.VANILLA) return null;
        if (!TntConfig.allExplosions) {
            if (source == null) return null;
            EntityType<?> t = source.getType();
            if (t != EntityType.TNT && t != EntityType.TNT_MINECART) return null;
        }
        try {
            if (TntConfig.adaptive) observe(level);
            McProbe probe = new McProbe(level, calc, self);
            LongSet set = ExplosionCore.compute(probe, c.x, c.y, c.z, radius, fire,
                    () -> level.getRandom().nextFloat(), TntConfig.params());
            if (set == null) return null;
            List<BlockPos> out = new ArrayList<>(set.size());
            set.forEach(p -> out.add(new BlockPos(
                    ExplosionCore.unpackX(p), ExplosionCore.unpackY(p), ExplosionCore.unpackZ(p))));
            return out;
        } catch (Throwable t) {
            failed = true; // bir kez uyar, sonra vanilla'ya geri döner; oyun çökmez
            System.err.println("[TNTOptimizer] Hızlı hesaplama hata verdi, vanilla'ya dönülüyor: " + t);
            t.printStackTrace();
            return null;
        }
    }

    private static final class McProbe implements BlockProbe {
        /** Yalnızca düz vanilla hesaplayıcı için: blok durumu -> direnç (konumdan bağımsız). */
        private static final IdentityHashMap<BlockState, Float> CACHE = new IdentityHashMap<>();

        private final ServerLevel level;
        private final ExplosionDamageCalculator calc;
        private final Explosion explosion;
        private final boolean plain;
        private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        McProbe(ServerLevel level, ExplosionDamageCalculator calc, Explosion explosion) {
            this.level = level;
            this.calc = calc;
            this.explosion = explosion;
            this.plain = calc.getClass() == ExplosionDamageCalculator.class;
        }

        private float calcRes(BlockState st) {
            Optional<Float> o = calc.getBlockExplosionResistance(explosion, level, pos, st, st.getFluidState());
            return o.isPresent() ? o.get() : Float.NaN;
        }

        @Override
        public float resistance(int x, int y, int z) {
            pos.set(x, y, z);
            BlockState st = level.getBlockState(pos);
            if (plain) {
                Float c = CACHE.get(st);
                if (c == null) {
                    c = calcRes(st);
                    CACHE.put(st, c);
                }
                return c;
            }
            return calcRes(st);
        }

        @Override
        public boolean destroyable(int x, int y, int z, float remaining) {
            if (plain) return true;
            pos.set(x, y, z);
            return calc.shouldBlockExplode(explosion, level, pos, level.getBlockState(pos), remaining);
        }

        @Override
        public boolean outside(int x, int y, int z) {
            return level.isOutsideBuildHeight(y);
        }
    }
}
