package dev.tntoptimizer.api;

import org.bukkit.Location;
import org.bukkit.World;

import java.util.function.Predicate;

/**
 * TNT Optimizer genel API'si. Başka eklentiler {@code ServicesManager} üzerinden alır:
 * <pre>{@code
 * TntOptimizerApi api = Bukkit.getServicesManager().load(TntOptimizerApi.class);
 * if (api != null) double tps = api.getTps();
 * }</pre>
 * Tüm yöntemler sunucu ana thread'inden çağrılmalıdır.
 */
public interface TntOptimizerApi {

    /** Otomatik uyum ölçeği, 0.0-1.0 (1.0 = sunucu sağlıklı, sınırlar gevşek). */
    float getScale();

    /** Motorun gözlemlediği yaklaşık TPS. */
    double getTps();

    /** Bu dünyada motor etkin mi (enabled + dünya filtresi)? Konum/yetki muafiyetlerini hesaba katmaz. */
    boolean isActive(World world);

    /** Sayaçların anlık görüntüsü. */
    Stats getStats();

    /**
     * Konuma göre muafiyet ekler: {@code true} dönen konumdaki patlamalar tamamen vanilla yolundan gider.
     * (Örn. bir bölge koruma eklentisi bunu kullanır.) Yüklenicinin kaldırması gerekir.
     */
    void addExemption(Predicate<Location> exempt);

    void removeExemption(Predicate<Location> exempt);

    /** @param queued bekleyen blok kaldırma işleri; @param groupQueued gruplanmış patlamalar; @param deferredQueued ertelenenler. */
    record Stats(long fast, long grouped, long merged, long deferred, long removedBlocks,
                 int queued, int groupQueued, int deferredQueued, int trackedTnt) {}
}
