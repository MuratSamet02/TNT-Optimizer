package dev.tntoptimizer.fabric.mixin;

import dev.tntoptimizer.fabric.BlockQueue;
import dev.tntoptimizer.fabric.TntConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerExplosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * DENEYSEL (varsayılan kapalı: {@code deferBlocks}). Çok büyük patlamalarda blok kaldırmanın ilk
 * {@code deferBlocksPerTick} kadarı hemen, kalanı sonraki tick'lerde yapılır; vanilla'nın kendi
 * {@code interactWithBlocks} mantığı değişmeden çağrılır. Ayrı, zorunlu olmayan mixin yapılandırmasındadır:
 * hedef bulunamazsa mod yine çalışır, yalnızca bu özellik devre dışı kalır. Bilinen kısıtlar: ateş
 * (fire) ertelenen bloklar için yerleşmeyebilir; kazanç ölçülmedi.
 */
@Mixin(ServerExplosion.class)
public abstract class ServerExplosionBlocksMixin {

    @Shadow
    protected abstract void interactWithBlocks(List<BlockPos> positions);

    @Inject(method = "interactWithBlocks", at = @At("HEAD"), cancellable = true, require = 0)
    private void tntopt$split(List<BlockPos> positions, CallbackInfo ci) {
        if (!TntConfig.enabled || !TntConfig.deferBlocks || BlockQueue.reentrant) return;
        int n = TntConfig.deferBlocksPerTick;
        if (positions.size() <= n) return;

        List<BlockPos> head = new ArrayList<>(positions.subList(0, n));
        List<BlockPos> rest = new ArrayList<>(positions.subList(n, positions.size()));
        BlockQueue.reentrant = true;
        try {
            this.interactWithBlocks(head);
        } finally {
            BlockQueue.reentrant = false;
        }
        BlockQueue.add(() -> this.interactWithBlocks(rest), rest.size());
        ci.cancel();
    }
}
