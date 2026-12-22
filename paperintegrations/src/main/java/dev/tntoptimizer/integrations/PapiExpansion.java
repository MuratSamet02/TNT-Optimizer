package dev.tntoptimizer.integrations;

import dev.tntoptimizer.api.TntOptimizerApi;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

/** %tntopt_scale% (yüzde), _tps, _fast, _grouped, _merged, _deferred, _removed, _queue, _tracked */
final class PapiExpansion extends PlaceholderExpansion {

    private final TntOptimizerApi api;
    private final String version;

    PapiExpansion(TntOptimizerApi api, String version) {
        this.api = api;
        this.version = version;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "tntopt";
    }

    @Override
    public @NotNull String getAuthor() {
        return "TNT-Optimizer";
    }

    @Override
    public @NotNull String getVersion() {
        return version;
    }

    @Override
    public boolean persist() {
        return true; // PAPI yeniden yüklense de kaydı korunur
    }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {
        TntOptimizerApi.Stats s = api.getStats();
        return switch (params.toLowerCase(Locale.ROOT)) {
            case "scale" -> String.valueOf(Math.round(api.getScale() * 100f));
            case "tps" -> String.format(Locale.ROOT, "%.1f", api.getTps());
            case "fast" -> String.valueOf(s.fast());
            case "grouped" -> String.valueOf(s.grouped());
            case "merged" -> String.valueOf(s.merged());
            case "deferred" -> String.valueOf(s.deferred());
            case "removed" -> String.valueOf(s.removedBlocks());
            case "queue" -> String.valueOf(s.queued() + s.groupQueued() + s.deferredQueued());
            case "tracked" -> String.valueOf(s.trackedTnt());
            default -> null; // bilinmeyen yer tutucu: PAPI olduğu gibi bırakır
        };
    }
}
