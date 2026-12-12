package dev.tntoptimizer.fabric.client;

import dev.tntoptimizer.core.CoreStats;
import dev.tntoptimizer.fabric.TntConfig;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

/** Mod Menu ayar ekranı. Değerler tıklayınca sıradakine geçer ve anında kaydedilir. */
public final class ConfigScreen extends Screen {

    private static final float[] AUTO_STEPS = {3f, 4f, 5f, 6f, 8f, 10f, 12f, 16f, 24f};
    private static final float[] RESIST_STEPS = {0.8f, 1.0f, 1.2f, 1.5f};
    private static final int[] PARTICLE_STEPS = {50, 100, 200, 400, 800};
    private static final int[] PCULL_STEPS = {0, 32, 48, 64, 96};
    private static final int[] TNT_BUDGET_STEPS = {50, 100, 150, 300, 600};
    private static final int[] TNT_DIST_STEPS = {32, 48, 64, 96, 128};

    private final Screen parent;
    private final java.util.List<Runnable> refreshers = new java.util.ArrayList<>();

    public ConfigScreen(Screen parent) {
        super(Component.literal("TNT Optimizer"));
        this.parent = parent;
    }

    private static String onOff(boolean b) {
        return b ? "AÇIK" : "KAPALI";
    }

    private static float nextF(float[] a, float cur) {
        int best = 0;
        for (int i = 0; i < a.length; i++) {
            if (Math.abs(a[i] - cur) < Math.abs(a[best] - cur)) best = i;
        }
        return a[(best + 1) % a.length];
    }

    private static int nextI(int[] a, int cur) {
        int best = 0;
        for (int i = 0; i < a.length; i++) {
            if (Math.abs(a[i] - cur) < Math.abs(a[best] - cur)) best = i;
        }
        return a[(best + 1) % a.length];
    }

    private void option(int col, int row, Supplier<String> label, Runnable click) {
        int w = 170, gap = 8;
        int x = col == 0 ? this.width / 2 - w - gap / 2 : this.width / 2 + gap / 2;
        int y = 36 + row * 22;
        Button btn = addRenderableWidget(Button.builder(Component.literal(label.get()), b -> {
            click.run();
            TntConfig.save();
            b.setMessage(Component.literal(label.get()));
        }).bounds(x, y, w, 20).build());
        refreshers.add(() -> btn.setMessage(Component.literal(label.get())));
    }

    @Override
    protected void init() {
        refreshers.clear();
        Button title = Button.builder(Component.literal("TNT Optimizer — Ayarlar"), b -> {})
                .bounds(this.width / 2 - 174, 10, 348, 20).build();
        title.active = false;
        addRenderableWidget(title);

        option(0, 0, () -> "Optimizasyon: " + onOff(TntConfig.enabled),
                () -> TntConfig.enabled = !TntConfig.enabled);
        option(1, 0, () -> "Kapsam: " + (TntConfig.allExplosions ? "Tüm patlamalar" : "Sadece TNT"),
                () -> TntConfig.allExplosions = !TntConfig.allExplosions);

        option(0, 1, () -> "Algoritma: " + TntConfig.algorithm,
                () -> TntConfig.algorithm = TntConfig.algorithm.next());
        option(1, 1, () -> "AUTO sınırı: güç ≤ " + TntConfig.autoMaxPower,
                () -> TntConfig.autoMaxPower = nextF(AUTO_STEPS, TntConfig.autoMaxPower));

        option(0, 2, () -> "Direnç çarpanı: " + TntConfig.resistanceFactor,
                () -> TntConfig.resistanceFactor = nextF(RESIST_STEPS, TntConfig.resistanceFactor));
        option(1, 2, () -> "Adaptif ışın: " + onOff(TntConfig.adaptiveRays),
                () -> TntConfig.adaptiveRays = !TntConfig.adaptiveRays);

        option(0, 3, () -> "Otomatik uyum: " + onOff(TntConfig.adaptive),
                () -> TntConfig.adaptive = !TntConfig.adaptive);
        option(1, 3, () -> "TNT birleştirme: " + onOff(TntConfig.mergeTnt),
                () -> TntConfig.mergeTnt = !TntConfig.mergeTnt);

        option(0, 4, () -> "Partikül sınırı (FPS): " + onOff(TntConfig.reduceParticles),
                () -> TntConfig.reduceParticles = !TntConfig.reduceParticles);
        option(1, 4, () -> "Partikül bütçesi: " + TntConfig.particleBudget + " / tick",
                () -> TntConfig.particleBudget = nextI(PARTICLE_STEPS, TntConfig.particleBudget));

        option(0, 5, () -> "Partikül mesafesi: " + (TntConfig.particleCullDistance == 0 ? "Sınırsız" : TntConfig.particleCullDistance + " blok"),
                () -> TntConfig.particleCullDistance = nextI(PCULL_STEPS, TntConfig.particleCullDistance));
        option(1, 5, () -> "TNT çizim sınırı: " + onOff(TntConfig.limitTntRender),
                () -> TntConfig.limitTntRender = !TntConfig.limitTntRender);

        option(0, 6, () -> "TNT çizim bütçesi: " + TntConfig.tntRenderBudget,
                () -> TntConfig.tntRenderBudget = nextI(TNT_BUDGET_STEPS, TntConfig.tntRenderBudget));
        option(1, 6, () -> "TNT çizim mesafesi: " + TntConfig.tntRenderDistance + " blok",
                () -> TntConfig.tntRenderDistance = nextI(TNT_DIST_STEPS, TntConfig.tntRenderDistance));

        Button presetBtn = Button.builder(Component.literal("Ön ayar: " + TntConfig.PRESETS[TntConfig.preset] + "  (tıkla: sıradaki)"), b -> {
            TntConfig.applyPreset(TntConfig.preset + 1);
            TntConfig.save();
            b.setMessage(Component.literal("Ön ayar: " + TntConfig.PRESETS[TntConfig.preset] + "  (tıkla: sıradaki)"));
            for (Runnable r : refreshers) r.run();
        }).bounds(this.width / 2 - 174, 36 + 7 * 22, 348, 20).build();
        addRenderableWidget(presetBtn);

        Button stats = Button.builder(Component.literal(
                "Hesaplanan: " + CoreStats.explosions + " patlama | ort. "
                        + String.format("%.0f", CoreStats.avgMicros()) + " µs | uyum %"
                        + dev.tntoptimizer.fabric.ExplosionHook.scalePercent()), b -> {})
                .bounds(this.width / 2 - 174, 36 + 8 * 22, 348, 20).build();
        stats.active = false;
        addRenderableWidget(stats);

        addRenderableWidget(Button.builder(Component.literal("Bitti"), b -> onClose())
                .bounds(this.width / 2 - 100, 36 + 9 * 22 + 4, 200, 20).build());
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }
}
