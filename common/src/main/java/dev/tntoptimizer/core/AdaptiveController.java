package dev.tntoptimizer.core;

/**
 * Tick süresine bakarak 0..1 arası bir "ölçek" üretir: sunucu yorulunca ölçek düşer (daha sert
 * gruplama, daha küçük bütçe), rahatlayınca yavaşça 1'e döner. Platform her tick süresini bildirir.
 */
public final class AdaptiveController {

    private final float min;
    private double smooth = 50.0;
    private float scale = 1f;

    public AdaptiveController(float min) {
        this.min = Math.max(0.05f, Math.min(1f, min));
    }

    /** @param ms iki ardışık tick arasındaki gerçek süre (sağlıklı sunucuda ~50). */
    public void onTickInterval(double ms) {
        if (ms > 2000.0) ms = 2000.0;
        smooth = smooth * 0.6 + ms * 0.4;
        if (smooth > 52.0) scale = Math.max(min, scale * 0.85f);
        else if (smooth < 50.8) scale = Math.min(1f, scale + 0.02f);
    }

    public float scale() {
        return scale;
    }

    public double tps() {
        return Math.min(20.0, 1000.0 / Math.max(smooth, 50.0));
    }

    public void reset() {
        smooth = 50.0;
        scale = 1f;
    }
}
