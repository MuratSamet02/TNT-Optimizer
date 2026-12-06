package dev.tntoptimizer.core;

public final class Params {
    public Algorithm algorithm = Algorithm.AUTO;
    /** AUTO modunda bu güce kadar WAVEFRONT kullanılır. */
    public float autoMaxPower = 5f;
    /** WAVEFRONT direnç çarpanı (büyük = daha küçük krater). */
    public float resistanceFactor = 1.0f;
    /** Büyük patlamalarda ışın sayısını güce göre artır (boşlukları azaltır). */
    public boolean adaptiveRays = true;
}
