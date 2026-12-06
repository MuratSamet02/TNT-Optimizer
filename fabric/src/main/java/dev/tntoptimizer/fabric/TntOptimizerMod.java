package dev.tntoptimizer.fabric;

import net.fabricmc.api.ModInitializer;

public final class TntOptimizerMod implements ModInitializer {
    @Override
    public void onInitialize() {
        TntConfig.load();
    }
}
