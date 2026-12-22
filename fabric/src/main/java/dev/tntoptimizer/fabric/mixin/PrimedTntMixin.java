package dev.tntoptimizer.fabric.mixin;

import dev.tntoptimizer.fabric.DeferQueue;
import dev.tntoptimizer.fabric.TntConfig;
import dev.tntoptimizer.fabric.TntMerge;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Özdeş TNT birleştirme (birebir sonuç): konumu, hızı ve fitili aynı olan TNT'ler tek entity olur.
 * Patlarken birleşen sayısı kadar patlama uygulanır. Bu mixin ayrı, "zorunlu olmayan" bir
 * yapılandırmadadır; hedef bulunamazsa mod yine çalışır, sadece bu özellik devre dışı kalır.
 */
@Mixin(targets = "net.minecraft.world.entity.item.PrimedTnt")
public abstract class PrimedTntMixin implements TntMerge {

    @Unique
    private int tntopt$merged = 1;

    @Shadow
    public abstract int getFuse();

    @Shadow
    protected abstract void explode();

    @Override
    public int tntopt$getMerged() {
        return tntopt$merged;
    }

    @Override
    public void tntopt$setMerged(int v) {
        tntopt$merged = v;
    }

    @Override
    public int tntopt$fuse() {
        return getFuse();
    }

    @Inject(method = "tick", at = @At("HEAD"), require = 0)
    private void tntopt$merge(CallbackInfo ci) {
        if (!TntConfig.enabled || !TntConfig.mergeTnt) return;
        Entity self = (Entity) (Object) this;
        if (!(self.level() instanceof ServerLevel sl) || self.tickCount > 1) return;

        AABB box = self.getBoundingBox();
        for (Entity o : sl.getEntitiesOfClass(Entity.class, box)) {
            if (o == self || o.isRemoved() || o.getType() != EntityType.TNT) continue;
            if (o.tickCount != self.tickCount) continue;
            TntMerge m = (TntMerge) (Object) o;
            if (o.getX() == self.getX() && o.getY() == self.getY() && o.getZ() == self.getZ()
                    && o.getDeltaMovement().equals(self.getDeltaMovement())
                    && m.tntopt$fuse() == getFuse()) {
                tntopt$merged += m.tntopt$getMerged();
                o.discard();
            }
        }
    }

    @Inject(method = "explode", at = @At("HEAD"), cancellable = true, require = 0)
    private void tntopt$stack(CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        // Deneysel yoğun patlama erteleme: iptal yok, yalnızca sonraki tick'lere yayılır
        if (TntConfig.enabled && TntConfig.denseDefer && !DeferQueue.bypass
                && self.level() instanceof ServerLevel sl && DeferQueue.over(sl.getGameTime())) {
            DeferQueue.add(this::explode);
            ci.cancel();
            return;
        }
        int n = tntopt$merged;
        if (n <= 1) return;
        tntopt$merged = 1; // iç çağrılarda tekrar girmesin
        int cap = Math.min(n, TntConfig.maxMergedExplosions);
        long t0 = System.nanoTime();
        boolean prev = DeferQueue.bypass;
        DeferQueue.bypass = true; // yığın döngüsündeki iç patlamalar ertelenmesin
        try {
            for (int i = 1; i < cap; i++) {
                if (System.nanoTime() - t0 > 30_000_000L) break; // sunucu takılmasın: en fazla ~30 ms
                this.explode();
            }
        } finally {
            DeferQueue.bypass = prev;
        }
    }
}
