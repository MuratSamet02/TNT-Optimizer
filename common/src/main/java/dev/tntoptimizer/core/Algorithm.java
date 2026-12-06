package dev.tntoptimizer.core;

public enum Algorithm {
    /** Küçük patlamalarda WAVEFRONT, büyüklerde RAY_CACHE seçer. */
    AUTO,
    /** Her bloğu yalnızca bir kez okuyan, en hızlı yöntem (krater vanilla'dan biraz farklı olur). */
    WAVEFRONT,
    /** Vanilla ile aynı 1352 ışın; tekrar eden okumaları atlar. */
    RAY_CACHE,
    /** Hiçbir şeye dokunma (vanilla). */
    VANILLA;

    public Algorithm next() {
        Algorithm[] v = values();
        return v[(ordinal() + 1) % v.length];
    }

    public static Algorithm parse(String s, Algorithm def) {
        try {
            return valueOf(s.trim().toUpperCase());
        } catch (Exception e) {
            return def;
        }
    }
}
