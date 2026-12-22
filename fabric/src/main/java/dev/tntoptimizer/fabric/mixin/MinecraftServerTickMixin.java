package dev.tntoptimizer.fabric.mixin;

import dev.tntoptimizer.fabric.BlockQueue;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;

/** Ertelenmiş blok kaldırma kuyruğunu her tick sonunda boşaltır; sunucu kapanırken temizler. */
@Mixin(MinecraftServer.class)
public abstract class MinecraftServerTickMixin {

    @Inject(method = "tickServer", at = @At("TAIL"), require = 0)
    private void tntopt$drain(BooleanSupplier hasTimeLeft, CallbackInfo ci) {
        BlockQueue.drain();
        dev.tntoptimizer.fabric.DeferQueue.drain();
    }

    @Inject(method = "stopServer", at = @At("HEAD"), require = 0)
    private void tntopt$clear(CallbackInfo ci) {
        BlockQueue.clear();
        dev.tntoptimizer.fabric.DeferQueue.clear();
    }
}
