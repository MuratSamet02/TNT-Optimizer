package dev.tntoptimizer.fabric.client.mixin;

import dev.tntoptimizer.fabric.TntConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Patlama partiküllerini hem sayıya hem uzaklığa göre sınırlar (FPS). */
@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {

    private static long tntopt$windowStart;
    private static int tntopt$count;

    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true, require = 0)
    private void tntopt$limit(ParticleOptions options, double x, double y, double z,
                              double xs, double ys, double zs, CallbackInfoReturnable<Particle> cir) {
        if (!TntConfig.reduceParticles) return;
        if (options.getType() != ParticleTypes.EXPLOSION && options.getType() != ParticleTypes.EXPLOSION_EMITTER) return;

        int cull = TntConfig.particleCullDistance;
        if (cull > 0) {
            var player = Minecraft.getInstance().player;
            if (player != null) {
                double dx = x - player.getX(), dy = y - player.getY(), dz = z - player.getZ();
                if (dx * dx + dy * dy + dz * dz > (double) cull * cull) {
                    cir.setReturnValue(null);
                    return;
                }
            }
        }
        long now = System.nanoTime();
        if (now - tntopt$windowStart > 50_000_000L) {
            tntopt$windowStart = now;
            tntopt$count = 0;
        }
        if (++tntopt$count > TntConfig.particleBudget) cir.setReturnValue(null);
    }
}
