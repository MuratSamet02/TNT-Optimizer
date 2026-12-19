package dev.tntoptimizer.fabric.client;

import dev.tntoptimizer.core.CoreStats;
import dev.tntoptimizer.fabric.ExplosionHook;
import dev.tntoptimizer.fabric.TntConfig;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Ayar ekranı (Mod Menu / NeoForge / Forge). Metinler Minecraft'ın dil dosyalarından gelir
 * (assets/tntoptimizer/lang/*.json), yani oyunun diline otomatik uyar. Değerler tıklayınca sıradakine geçer.
 */
public final class ConfigScreen extends Screen {

    private static final float[] AUTO_STEPS = {3f, 4f, 5f, 6f, 8f, 10f, 12f, 16f, 24f};
    private static final float[] RESIST_STEPS = {0.8f, 1.0f, 1.2f, 1.5f};
    private static final int[] PARTICLE_STEPS = {50, 100, 200, 400, 800};
    private static final int[] PCULL_STEPS = {0, 32, 48, 64, 96};
    private static final int[] TNT_BUDGET_STEPS = {50, 100, 150, 300, 600};
    private static final int[] TNT_DIST_STEPS = {32, 48, 64, 96, 128};

    private final Screen parent;
    private final List<Runnable> refreshers = new ArrayList<>();

    public ConfigScreen(Screen parent) {
        super(Component.translatable("tntoptimizer.screen.title"));
        this.parent = parent;
    }

    private static Component tr(String key, Object... args) {
        return Component.translatable(key, args);
    }

    private static Component onOff(boolean b) {
        return tr(b ? "tntoptimizer.on" : "tntoptimizer.off");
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

    private void option(int col, int row, Supplier<Component> label, Runnable click) {
        int w = 170, gap = 8;
        int x = col == 0 ? this.width / 2 - w - gap / 2 : this.width / 2 + gap / 2;
        int y = 36 + row * 22;
        Button btn = addRenderableWidget(Button.builder(label.get(), b -> {
            click.run();
            TntConfig.save();
            b.setMessage(label.get());
        }).bounds(x, y, w, 20).build());
        refreshers.add(() -> btn.setMessage(label.get()));
    }

    private static Component presetLabel() {
        return tr("tntoptimizer.opt.preset", tr("tntoptimizer.preset." + TntConfig.preset));
    }

    @Override
    protected void init() {
        refreshers.clear();

        Button title = Button.builder(tr("tntoptimizer.screen.heading"), b -> {})
                .bounds(this.width / 2 - 174, 10, 348, 20).build();
        title.active = false;
        addRenderableWidget(title);

        option(0, 0, () -> tr("tntoptimizer.opt.enabled", onOff(TntConfig.enabled)),
                () -> TntConfig.enabled = !TntConfig.enabled);
        option(1, 0, () -> tr("tntoptimizer.opt.scope",
                        tr(TntConfig.allExplosions ? "tntoptimizer.scope.all" : "tntoptimizer.scope.tnt")),
                () -> TntConfig.allExplosions = !TntConfig.allExplosions);

        option(0, 1, () -> tr("tntoptimizer.opt.algorithm", TntConfig.algorithm.toString()),
                () -> TntConfig.algorithm = TntConfig.algorithm.next());
        option(1, 1, () -> tr("tntoptimizer.opt.auto_limit", TntConfig.autoMaxPower),
                () -> TntConfig.autoMaxPower = nextF(AUTO_STEPS, TntConfig.autoMaxPower));

        option(0, 2, () -> tr("tntoptimizer.opt.resistance", TntConfig.resistanceFactor),
                () -> TntConfig.resistanceFactor = nextF(RESIST_STEPS, TntConfig.resistanceFactor));
        option(1, 2, () -> tr("tntoptimizer.opt.adaptive_rays", onOff(TntConfig.adaptiveRays)),
                () -> TntConfig.adaptiveRays = !TntConfig.adaptiveRays);

        option(0, 3, () -> tr("tntoptimizer.opt.adaptive", onOff(TntConfig.adaptive)),
                () -> TntConfig.adaptive = !TntConfig.adaptive);
        option(1, 3, () -> tr("tntoptimizer.opt.merge", onOff(TntConfig.mergeTnt)),
                () -> TntConfig.mergeTnt = !TntConfig.mergeTnt);

        option(0, 4, () -> tr("tntoptimizer.opt.particles", onOff(TntConfig.reduceParticles)),
                () -> TntConfig.reduceParticles = !TntConfig.reduceParticles);
        option(1, 4, () -> tr("tntoptimizer.opt.particle_budget", TntConfig.particleBudget),
                () -> TntConfig.particleBudget = nextI(PARTICLE_STEPS, TntConfig.particleBudget));

        option(0, 5, () -> tr("tntoptimizer.opt.particle_dist",
                        TntConfig.particleCullDistance == 0 ? tr("tntoptimizer.unlimited")
                                : tr("tntoptimizer.blocks", TntConfig.particleCullDistance)),
                () -> TntConfig.particleCullDistance = nextI(PCULL_STEPS, TntConfig.particleCullDistance));
        option(1, 5, () -> tr("tntoptimizer.opt.tnt_render", onOff(TntConfig.limitTntRender)),
                () -> TntConfig.limitTntRender = !TntConfig.limitTntRender);

        option(0, 6, () -> tr("tntoptimizer.opt.tnt_budget", TntConfig.tntRenderBudget),
                () -> TntConfig.tntRenderBudget = nextI(TNT_BUDGET_STEPS, TntConfig.tntRenderBudget));
        option(1, 6, () -> tr("tntoptimizer.opt.tnt_dist", TntConfig.tntRenderDistance),
                () -> TntConfig.tntRenderDistance = nextI(TNT_DIST_STEPS, TntConfig.tntRenderDistance));

        Button presetBtn = Button.builder(presetLabel(), b -> {
            TntConfig.applyPreset(TntConfig.preset + 1);
            TntConfig.save();
            b.setMessage(presetLabel());
            for (Runnable r : refreshers) r.run();
        }).bounds(this.width / 2 - 174, 36 + 7 * 22, 348, 20).build();
        addRenderableWidget(presetBtn);

        Button stats = Button.builder(tr("tntoptimizer.stats", CoreStats.explosions,
                        String.format("%.0f", CoreStats.avgMicros()), ExplosionHook.scalePercent()), b -> {})
                .bounds(this.width / 2 - 174, 36 + 8 * 22, 348, 20).build();
        stats.active = false;
        addRenderableWidget(stats);

        addRenderableWidget(Button.builder(tr("tntoptimizer.done"), b -> onClose())
                .bounds(this.width / 2 - 100, 36 + 9 * 22 + 4, 200, 20).build());
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }
}
