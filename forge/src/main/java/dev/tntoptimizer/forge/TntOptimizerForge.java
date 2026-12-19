package dev.tntoptimizer.forge;

import dev.tntoptimizer.fabric.TntConfig;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;

/** Forge girişi: ayar dosyasını yükler. (Ayar ekranı bu deneysel sürümde yok; config/tntoptimizer.json düzenlenir.) */
@Mod("tntoptimizer")
public final class TntOptimizerForge {
    public TntOptimizerForge() {
        TntConfig.configDir = () -> FMLPaths.CONFIGDIR.get();
        TntConfig.load();
    }
}
