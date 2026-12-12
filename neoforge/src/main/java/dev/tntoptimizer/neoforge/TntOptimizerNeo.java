package dev.tntoptimizer.neoforge;

import dev.tntoptimizer.fabric.TntConfig;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;

/** Ortak (sunucu + istemci) başlangıç: ayar dosyasını yükler. */
@Mod("tntoptimizer")
public final class TntOptimizerNeo {
    public TntOptimizerNeo() {
        TntConfig.configDir = () -> FMLPaths.CONFIGDIR.get();
        TntConfig.load();
    }
}
