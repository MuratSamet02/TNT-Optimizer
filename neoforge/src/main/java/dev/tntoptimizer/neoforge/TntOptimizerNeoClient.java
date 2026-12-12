package dev.tntoptimizer.neoforge;

import dev.tntoptimizer.fabric.client.ConfigScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/** Yalnızca istemcide: mod listesindeki "Ayarlar" düğmesi için ayar ekranını kaydeder. */
@Mod(value = "tntoptimizer", dist = Dist.CLIENT)
public final class TntOptimizerNeoClient {
    public TntOptimizerNeoClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (IConfigScreenFactory) (modContainer, parent) -> new ConfigScreen(parent));
    }
}
