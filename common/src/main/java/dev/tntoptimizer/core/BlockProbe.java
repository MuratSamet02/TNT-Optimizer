package dev.tntoptimizer.core;

/** Dünyaya erişimin en küçük soyutlaması. Platform (Paper/Fabric) burayı doldurur. */
public interface BlockProbe {

    /** Patlama direnci; blok yoksa/havaysa NaN. Yüklenmemiş bölge için +Infinity. */
    float resistance(int x, int y, int z);

    /** Bu blok patlamada yok edilebilir mi? */
    default boolean destroyable(int x, int y, int z, float remaining) {
        return true;
    }

    /** Dünya yükseklik sınırlarının dışında mı? */
    default boolean outside(int x, int y, int z) {
        return false;
    }
}
