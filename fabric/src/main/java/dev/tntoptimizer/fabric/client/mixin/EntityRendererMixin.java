package dev.tntoptimizer.fabric.client.mixin;

import dev.tntoptimizer.fabric.TntConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Çok sayıda TNT varken istemcide çizilen TNT sayısını ve uzaklığını sınırlar (FPS). */
@Mixin(targets = "net.minecraft.client.renderer.entity.EntityRenderer")
public abstract class EntityRendererMixin {

    private static long tntopt$window;
    private static int tntopt$count;

    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true, require = 0)
    private void tntopt$cullTnt(Entity entity, @Coerce Object frustum, double camX, double camY, double camZ,
                                CallbackInfoReturnable<Boolean> cir) {
        if (!TntConfig.limitTntRender || entity.getType() != EntityType.TNT) return;

        double dx = entity.getX() - camX, dy = entity.getY() - camY, dz = entity.getZ() - camZ;
        double lim = TntConfig.tntRenderDistance;
        if (dx * dx + dy * dy + dz * dz > lim * lim) {
            cir.setReturnValue(false);
            return;
        }
        long now = System.nanoTime();
        if (now - tntopt$window > 8_000_000L) {
            tntopt$window = now;
            tntopt$count = 0;
        }
        if (++tntopt$count > TntConfig.tntRenderBudget) cir.setReturnValue(false);
    }
}
