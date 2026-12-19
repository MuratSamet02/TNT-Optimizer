package dev.tntoptimizer.paper;

import dev.tntoptimizer.core.CoreStats;
import dev.tntoptimizer.core.I18n;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Oyun içi ayar menüsü (çok dilli): sol tık artır / sonraki, sağ tık azalt, Shift büyük adım. */
public final class SettingsGui implements Listener {

    private static final int S_ENABLED = 10, S_ENGINE = 11, S_ALGO = 12, S_AUTO = 13, S_BPT = 14,
            S_DROP = 15, S_EPT = 16,
            S_EFFECT = 19, S_FIRE = 20, S_DAMAGE = 21, S_MERGEDROP = 22, S_TNTONLY = 23, S_ADAPTIVE = 24, S_DENSE = 25,
            S_DTHRESH = 28, S_CELL = 29, S_MERGETNT = 30, S_MERGEMIN = 31, S_LANG = 32,
            S_STATS = 49, S_RESET = 50;

    private static final String[] LANGS = {"auto", "en", "tr", "de", "es", "ru"};

    private final PaperSettings s;
    private final Explosions ex;

    public SettingsGui(PaperSettings s, Explosions ex) {
        this.s = s;
        this.ex = ex;
    }

    private static final class Holder implements InventoryHolder {
        Inventory inv;
        I18n.Lang lang = I18n.Lang.EN;

        @Override
        public Inventory getInventory() {
            return inv;
        }
    }

    public void open(Player p) {
        Holder h = new Holder();
        h.lang = s.lang(p.locale());
        h.inv = Bukkit.createInventory(h, 54, Component.text("TNT Optimizer", NamedTextColor.DARK_RED));
        render(h.inv, h.lang);
        p.openInventory(h.inv);
    }

    private static String t(I18n.Lang l, String key, Object... args) {
        return I18n.t(l, key, args);
    }

    private static String f1(double v) {
        return String.format(Locale.ROOT, "%.0f", v);
    }

    private void render(Inventory inv, I18n.Lang l) {
        ItemStack filler = item(Material.GRAY_STAINED_GLASS_PANE, " ", NamedTextColor.GRAY);
        for (int i = 0; i < inv.getSize(); i++) inv.setItem(i, filler);

        inv.setItem(S_ENABLED, toggle(l, s.enabled, "gui.enabled.name", "gui.enabled.l1"));
        inv.setItem(S_ENGINE, toggle(l, s.engine, "gui.engine.name", "gui.engine.l1", "gui.engine.l2"));
        inv.setItem(S_ALGO, item(Material.REDSTONE, t(l, "gui.algo.name", s.algorithm), NamedTextColor.GOLD,
                t(l, "gui.algo.l1"), t(l, "gui.algo.l2"), t(l, "gui.algo.l3"), t(l, "gui.algo.l4")));
        inv.setItem(S_AUTO, item(Material.COMPASS, t(l, "gui.auto.name", s.autoMaxPower), NamedTextColor.GOLD,
                t(l, "gui.auto.l1"), t(l, "gui.step_pm1")));
        inv.setItem(S_BPT, item(Material.TNT, t(l, "gui.bpt.name", s.blocksPerTick), NamedTextColor.GOLD,
                t(l, "gui.bpt.l1"), t(l, "gui.bpt.l2")));
        inv.setItem(S_DROP, item(Material.DROPPER, t(l, "gui.drop.name", s.dropPercent), NamedTextColor.GOLD,
                t(l, "gui.step_pm10")));
        String ept = s.explosionsPerTick == 0 ? t(l, "gui.unlimited") : t(l, "gui.per_tick", s.explosionsPerTick);
        inv.setItem(S_EPT, item(Material.CLOCK, t(l, "gui.ept.name", ept), NamedTextColor.GOLD,
                t(l, "gui.ept.l1"), t(l, "gui.ept.l2")));

        inv.setItem(S_EFFECT, item(Material.FIREWORK_STAR, t(l, "gui.effect.name", s.effectsPerTick), NamedTextColor.GOLD,
                t(l, "gui.effect.l1"), t(l, "gui.step_pm1")));
        inv.setItem(S_FIRE, toggle(l, s.fire, "gui.fire.name", "gui.fire.l1"));
        inv.setItem(S_DAMAGE, toggle(l, s.damageEntities, "gui.damage.name", "gui.damage.l1"));
        inv.setItem(S_MERGEDROP, toggle(l, s.mergeDrops, "gui.mergedrop.name", "gui.mergedrop.l1"));
        inv.setItem(S_TNTONLY, toggle(l, s.tntOnly, "gui.tntonly.name", "gui.tntonly.l1"));
        inv.setItem(S_ADAPTIVE, toggle(l, s.adaptive, "gui.adaptive.name", "gui.adaptive.l1", "gui.adaptive.l2"));
        inv.setItem(S_DENSE, toggle(l, s.denseGrouping, "gui.dense.name", "gui.dense.l1", "gui.dense.l2"));

        inv.setItem(S_DTHRESH, item(Material.COMPARATOR, t(l, "gui.dthresh.name", s.denseThreshold), NamedTextColor.GOLD,
                t(l, "gui.dthresh.l1"), t(l, "gui.dthresh.l2")));
        inv.setItem(S_CELL, item(Material.SPYGLASS, t(l, "gui.cell.name", s.groupCell), NamedTextColor.GOLD,
                t(l, "gui.cell.l1"), t(l, "gui.cell.l2")));
        inv.setItem(S_MERGETNT, toggle(l, s.mergeTnt, "gui.mergetnt.name", "gui.mergetnt.l1", "gui.mergetnt.l2"));
        inv.setItem(S_MERGEMIN, item(Material.HOPPER, t(l, "gui.mergemin.name", s.mergeMin), NamedTextColor.GOLD,
                t(l, "gui.mergemin.l1"), t(l, "gui.mergemin.l2")));
        inv.setItem(S_LANG, item(Material.WRITABLE_BOOK, t(l, "gui.lang.name", s.languageLabel(l)), NamedTextColor.LIGHT_PURPLE,
                t(l, "gui.lang.l1")));

        inv.setItem(S_STATS, item(Material.PAPER, t(l, "gui.stats.name"), NamedTextColor.AQUA,
                t(l, "gui.stats.s1", ex.fastCount),
                t(l, "gui.stats.s2", ex.groupedCount),
                t(l, "gui.stats.s3", ex.mergedCount, ex.trackedTnt()),
                t(l, "gui.stats.s4", ex.deferredCount),
                t(l, "gui.stats.s5", ex.removedBlocks, ex.queueSize()),
                t(l, "gui.stats.s6", Math.round(ex.scale() * 100), String.format(Locale.ROOT, "%.1f", ex.tps())),
                t(l, "gui.stats.s7", f1(CoreStats.avgMicros()))));
        inv.setItem(S_RESET, item(Material.BARRIER, t(l, "gui.reset.name"), NamedTextColor.RED, t(l, "gui.reset.l1")));
    }

    private static ItemStack toggle(I18n.Lang l, boolean on, String nameKey, String... loreKeys) {
        List<String> lore = new ArrayList<>();
        for (String k : loreKeys) lore.add(t(l, k));
        lore.add(t(l, "gui.click_toggle"));
        return item(on ? Material.LIME_DYE : Material.GRAY_DYE,
                t(l, nameKey) + ": " + t(l, on ? "gui.on" : "gui.off"),
                on ? NamedTextColor.GREEN : NamedTextColor.RED, lore.toArray(new String[0]));
    }

    private static ItemStack item(Material m, String name, NamedTextColor color, String... lore) {
        ItemStack it = new ItemStack(m);
        ItemMeta meta = it.getItemMeta();
        meta.displayName(Component.text(name, color).decoration(TextDecoration.ITALIC, false));
        if (lore.length > 0) {
            List<Component> l = new ArrayList<>();
            for (String line : lore) {
                l.add(Component.text(line, NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
            }
            meta.lore(l);
        }
        it.setItemMeta(meta);
        return it;
    }

    private String nextLanguage() {
        for (int i = 0; i < LANGS.length; i++) {
            if (LANGS[i].equals(s.language)) return LANGS[(i + 1) % LANGS.length];
        }
        return LANGS[0];
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getInventory().getHolder(false) instanceof Holder h)) return;
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player p)) return;
        if (e.getClickedInventory() != e.getInventory()) return;

        int dir = e.isLeftClick() ? 1 : (e.isRightClick() ? -1 : 0);
        if (dir == 0) return;
        boolean big = e.isShiftClick();

        switch (e.getRawSlot()) {
            case S_ENABLED -> s.enabled = !s.enabled;
            case S_ENGINE -> s.engine = !s.engine;
            case S_ALGO -> s.algorithm = s.algorithm.next();
            case S_AUTO -> s.autoMaxPower = clamp(s.autoMaxPower + dir, 1, 24);
            case S_BPT -> s.blocksPerTick = (int) clamp(s.blocksPerTick + dir * (big ? 50000 : 5000), 500, 1000000);
            case S_DROP -> s.dropPercent = (int) clamp(s.dropPercent + dir * 10, 0, 100);
            case S_EPT -> s.explosionsPerTick = (int) clamp(s.explosionsPerTick + dir * (big ? 100 : 10), 0, 5000);
            case S_EFFECT -> s.effectsPerTick = (int) clamp(s.effectsPerTick + dir, 0, 100);
            case S_FIRE -> s.fire = !s.fire;
            case S_DAMAGE -> s.damageEntities = !s.damageEntities;
            case S_MERGEDROP -> s.mergeDrops = !s.mergeDrops;
            case S_TNTONLY -> s.tntOnly = !s.tntOnly;
            case S_ADAPTIVE -> s.adaptive = !s.adaptive;
            case S_DENSE -> s.denseGrouping = !s.denseGrouping;
            case S_DTHRESH -> s.denseThreshold = (int) clamp(s.denseThreshold + dir * (big ? 10 : 2), 1, 500);
            case S_CELL -> s.groupCell = clamp(s.groupCell + dir * 0.5f, 0.5f, 6f);
            case S_MERGETNT -> s.mergeTnt = !s.mergeTnt;
            case S_MERGEMIN -> s.mergeMin = (int) clamp(s.mergeMin + dir * (big ? 64 : 8), 2, 5000);
            case S_LANG -> s.language = nextLanguage();
            case S_RESET -> ex.resetStats();
            default -> {
                return;
            }
        }
        s.save();
        h.lang = s.lang(p.locale());
        render(h.inv, h.lang);
        p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.6f, 1.0f);
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (e.getInventory().getHolder(false) instanceof Holder) e.setCancelled(true);
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }
}
