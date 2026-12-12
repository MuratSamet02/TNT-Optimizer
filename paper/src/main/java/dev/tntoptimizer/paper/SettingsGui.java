package dev.tntoptimizer.paper;

import dev.tntoptimizer.core.CoreStats;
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

/** Oyun içi ayar menüsü: sol tık artır / sonraki, sağ tık azalt, Shift büyük adım. */
public final class SettingsGui implements Listener {

    private static final int S_ENABLED = 10, S_ENGINE = 11, S_ALGO = 12, S_AUTO = 13, S_BPT = 14,
            S_DROP = 15, S_EPT = 16,
            S_EFFECT = 19, S_FIRE = 20, S_DAMAGE = 21, S_MERGEDROP = 22, S_TNTONLY = 23, S_ADAPTIVE = 24, S_DENSE = 25,
            S_DTHRESH = 28, S_CELL = 29, S_MERGETNT = 30, S_MERGEMIN = 31,
            S_STATS = 49, S_RESET = 50;

    private final PaperSettings s;
    private final Explosions ex;

    public SettingsGui(PaperSettings s, Explosions ex) {
        this.s = s;
        this.ex = ex;
    }

    private static final class Holder implements InventoryHolder {
        Inventory inv;

        @Override
        public Inventory getInventory() {
            return inv;
        }
    }

    public void open(Player p) {
        Holder h = new Holder();
        h.inv = Bukkit.createInventory(h, 54, Component.text("TNT Optimizer", NamedTextColor.DARK_RED));
        render(h.inv);
        p.openInventory(h.inv);
    }

    private void render(Inventory inv) {
        ItemStack filler = item(Material.GRAY_STAINED_GLASS_PANE, " ", NamedTextColor.GRAY);
        for (int i = 0; i < inv.getSize(); i++) inv.setItem(i, filler);

        inv.setItem(S_ENABLED, toggle(s.enabled, "Optimizasyon", "Tüm eklentiyi açar/kapatır"));
        inv.setItem(S_ENGINE, toggle(s.engine, "Hızlı motor", "Kapalıyken vanilla patlama çalışır", "Hiçbir patlama iptal edilmez"));
        inv.setItem(S_ALGO, item(Material.REDSTONE, "Algoritma: " + s.algorithm, NamedTextColor.GOLD,
                "AUTO: küçükte WAVEFRONT, büyükte RAY_CACHE", "WAVEFRONT: en hızlı (krater yaklaşık)",
                "RAY_CACHE: vanilla ile aynı krater", "Tıkla: sıradaki"));
        inv.setItem(S_AUTO, item(Material.COMPASS, "AUTO sınırı: güç ≤ " + s.autoMaxPower, NamedTextColor.GOLD,
                "Bu güce kadar WAVEFRONT kullanılır", "Sol: +1  Sağ: -1"));
        inv.setItem(S_BPT, item(Material.TNT, "Blok kaldırma: " + s.blocksPerTick + " / tick", NamedTextColor.GOLD,
                "Dev patlamalar bu hızla tick'lere yayılır", "Sol: +5000  Sağ: -5000  Shift: x10"));
        inv.setItem(S_DROP, item(Material.DROPPER, "Drop oranı: %" + s.dropPercent, NamedTextColor.GOLD, "Sol: +10  Sağ: -10"));
        inv.setItem(S_EPT, item(Material.CLOCK,
                "Patlama bütçesi: " + (s.explosionsPerTick == 0 ? "Sınırsız" : s.explosionsPerTick + " / tick"),
                NamedTextColor.GOLD, "Fazlası iptal edilmez, sonraki tick'e ertelenir", "Sol: +10  Sağ: -10  Shift: x10"));

        inv.setItem(S_EFFECT, item(Material.FIREWORK_STAR, "Ses/partikül: " + s.effectsPerTick + " / tick",
                NamedTextColor.GOLD, "İstemci FPS'ini korur", "Sol: +1  Sağ: -1"));
        inv.setItem(S_FIRE, toggle(s.fire, "Yangın", "Patlama yangın çıkarsın"));
        inv.setItem(S_DAMAGE, toggle(s.damageEntities, "Hasar ve itme", "Canlılara hasar + knockback"));
        inv.setItem(S_MERGEDROP, toggle(s.mergeDrops, "Drop birleştirme", "Aynı yerdeki droplar tek yığın"));
        inv.setItem(S_TNTONLY, toggle(s.tntOnly, "Sadece TNT", "Kapalıysa tüm patlamalar etkilenir"));
        inv.setItem(S_ADAPTIVE, toggle(s.adaptive, "Otomatik uyum", "TPS düşünce gruplama sertleşir,", "bütçeler küçülür; toparlanınca geri döner"));
        inv.setItem(S_DENSE, toggle(s.denseGrouping, "Yoğun patlama gruplama", "Eşik aşılınca yakın patlamalar", "tek yığın patlama olarak hesaplanır"));

        inv.setItem(S_DTHRESH, item(Material.COMPARATOR, "Gruplama eşiği: " + s.denseThreshold + " patlama/tick",
                NamedTextColor.GOLD, "Altında birebir vanilla yolu çalışır", "Sol: +2  Sağ: -2  Shift: x5"));
        inv.setItem(S_CELL, item(Material.SPYGLASS, "Grup hücresi: " + s.groupCell + " blok", NamedTextColor.GOLD,
                "Büyük = daha sert gruplama", "Sol: +0.5  Sağ: -0.5"));
        inv.setItem(S_MERGETNT, toggle(s.mergeTnt, "TNT birleştirme", "Konum/hız/fitili aynı TNT'ler", "tek entity olur (birebir sonuç)"));
        inv.setItem(S_MERGEMIN, item(Material.HOPPER, "Birleştirme başlangıcı: " + s.mergeMin + " TNT", NamedTextColor.GOLD,
                "Bu kadar TNT olunca tarama başlar", "Sol: +8  Sağ: -8  Shift: x8"));

        inv.setItem(S_STATS, item(Material.PAPER, "İstatistikler", NamedTextColor.AQUA,
                "Hızlı motor patlaması: " + ex.fastCount,
                "Gruplanan patlama: " + ex.groupedCount,
                "Birleştirilen TNT: " + ex.mergedCount + " (takipte: " + ex.trackedTnt() + ")",
                "Ertelenen patlama: " + ex.deferredCount,
                "Kaldırılan blok: " + ex.removedBlocks + " (kuyruk: " + ex.queueSize() + ")",
                "Uyum ölçeği: %" + Math.round(ex.scale() * 100) + "  |  TPS ≈ " + String.format("%.1f", ex.tps()),
                "Ortalama hesap: " + String.format("%.0f", CoreStats.avgMicros()) + " µs"));
        inv.setItem(S_RESET, item(Material.BARRIER, "İstatistikleri sıfırla", NamedTextColor.RED, "Tıkla"));
    }

    private static ItemStack toggle(boolean on, String name, String... lore) {
        List<String> l = new ArrayList<>(List.of(lore));
        l.add("Tıkla: aç / kapat");
        return item(on ? Material.LIME_DYE : Material.GRAY_DYE, name + ": " + (on ? "AÇIK" : "KAPALI"),
                on ? NamedTextColor.GREEN : NamedTextColor.RED, l.toArray(new String[0]));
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
            case S_RESET -> ex.resetStats();
            default -> {
                return;
            }
        }
        s.save();
        render(h.inv);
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
