package dev.tntoptimizer.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public final class TntOptimizerMod implements ModInitializer {
    @Override
    public void onInitialize() {
        TntConfig.configDir = () -> FabricLoader.getInstance().getConfigDir();
        TntConfig.load();
    }
}
