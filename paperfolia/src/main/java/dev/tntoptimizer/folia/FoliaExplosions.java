package dev.tntoptimizer.folia;

import dev.tntoptimizer.core.ExplosionCore;
import dev.tntoptimizer.core.LongSet;
import dev.tntoptimizer.core.Rnd;
import dev.tntoptimizer.paper.PaperEvents;
import dev.tntoptimizer.paper.PaperSettings;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Hanging;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Marker;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.entity.minecart.ExplosiveMinecart;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Folia için sade patlama motoru. Her patlama kendi bölge thread'inde hesaplanır ve uygulanır;
 * yalnızca o bölgenin sahip olduğu chunk'lar okunur/değiştirilir (sınırda krater kısıtlanır).
 * Gruplama, TNT birleştirme ve otomatik uyum bu sürümde YOKTUR.
 */
public final class FoliaExplosions implements Listener {

    private record DropKey(Material mat, long cell) {}

    private static final class DropAgg {
        final Location loc;
        int amount;
        DropAgg(Location loc) { this.loc = loc; }
    }

    private static final int[] DX = {1, -1, 0, 0, 0, 0};
    private static final int[] DY = {0, 0, 1, -1, 0, 0};
    private static final int[] DZ = {0, 0, 0, 0, 1, -1};

    private final Plugin plugin;
    private final PaperSettings s;
    private final Rnd rnd = () -> ThreadLocalRandom.current().nextFloat();
    private final AtomicInteger effects = new AtomicInteger();
    public final AtomicLong fastCount = new AtomicLong();
    public final AtomicLong removedBlocks = new AtomicLong();

    public FoliaExplosions(Plugin plugin, PaperSettings s) {
        this.plugin = plugin;
        this.s = s;
    }

    public void resetEffects() {
        effects.set(0);
    }

    private static boolean isTnt(Entity e) {
        return e instanceof TNTPrimed || e instanceof ExplosiveMinecart;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPrime(ExplosionPrimeEvent e) {
        if (!s.enabled || !s.engine) return;
        Entity ent = e.getEntity();
        if (s.tntOnly && !isTnt(ent)) return;
        if (!s.worldActive(ent.getWorld())
                || (ent instanceof org.bukkit.entity.TNTPrimed tp && tp.getSource() instanceof org.bukkit.entity.Player pl
                && pl.hasPermission("tntoptimizer.bypass"))) return; // muaf: vanilla devam etsin

        Location l = ent.getLocation();
        World w = l.getWorld();
        double x = l.getX(), y = l.getY() + 0.06125, z = l.getZ();
        float power = e.getRadius();
        boolean fire = e.getFire() || s.fire;
        Entity igniter = ent instanceof TNTPrimed t ? t.getSource() : null;

        FoliaProbe probe = new FoliaProbe(w);
        LongSet set = ExplosionCore.compute(probe, x, y, z, power, fire, rnd, s.params());
        if (set == null) return; // algoritma VANILLA: vanilla patlasın
        e.setCancelled(true);
        fastCount.incrementAndGet();

        long[] all = set.toArray();
        Location center = new Location(w, x, y, z);
        long[] toBreak = all;
        float yield = 1.0f;
        if (EntityExplodeEvent.getHandlerList().getRegisteredListeners().length > 0) {
            List<Block> blocks = new ArrayList<>();
            for (long p : all) {
                Block b = w.getBlockAt(ExplosionCore.unpackX(p), ExplosionCore.unpackY(p), ExplosionCore.unpackZ(p));
                if (!b.getType().isAir()) blocks.add(b);
            }
            EntityExplodeEvent ev = PaperEvents.explode(ent, center, blocks, 1.0f);
            if (ev != null) {
                Bukkit.getPluginManager().callEvent(ev);
                if (ev.isCancelled()) return;
                blocks = ev.blockList();
                yield = ev.getYield();
            }
            toBreak = new long[blocks.size()];
            int i = 0;
            for (Block b : blocks) toBreak[i++] = ExplosionCore.pack(b.getX(), b.getY(), b.getZ());
        }

        if (s.damageEntities) {
            try {
                hurtEntities(ent, igniter, probe, center, power, x, y, z);
            } catch (Throwable ignored) {
                // bölge sınırındaki erişim hatası: hasarı atla, patlama devam etsin
            }
        }

        float chance = Math.max(0f, Math.min(1f, yield)) * s.dropPercent / 100f;
        new Pending(w, toBreak, chance, igniter, center).run();

        if (effects.incrementAndGet() <= Math.max(1, s.effectsPerTick)) {
            w.playSound(center, Sound.ENTITY_GENERIC_EXPLODE, SoundCategory.BLOCKS, 4.0f,
                    0.7f + ThreadLocalRandom.current().nextFloat() * 0.3f);
            w.spawnParticle(power >= 2f ? Particle.EXPLOSION_EMITTER : Particle.EXPLOSION, center, 1);
        }
    }

    private void hurtEntities(Entity source, Entity igniter, FoliaProbe probe, Location center,
                              float power, double x, double y, double z) {
        double r = power * 2.0;
        World w = center.getWorld();
        Collection<Entity> list = w.getNearbyEntities(new BoundingBox(x - r, y - r, z - r, x + r, y + r, z + r));
        DamageSource src = null;
        for (Entity ent : list) {
            if (ent == source || !ent.isValid() || !Bukkit.isOwnedByCurrentRegion(ent)) continue;
            if (ent instanceof Hanging || ent instanceof Display || ent instanceof Marker || ent instanceof Interaction) continue;
            if (ent instanceof Player p && p.getGameMode() == GameMode.SPECTATOR) continue;
            Location el = ent.getLocation();
            double dist = Math.sqrt(el.distanceSquared(center)) / r;
            if (dist > 1.0) continue;
            double eyeY = el.getY() + (ent instanceof LivingEntity le ? le.getEyeHeight() : ent.getHeight() * 0.85);
            if (ent instanceof TNTPrimed) eyeY = el.getY();
            double dx = el.getX() - x, dy = eyeY - y, dz = el.getZ() - z;
            double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (len == 0.0) continue;

            double seen = 1.0;
            if (!(ent instanceof TNTPrimed)) {
                int visible = 0;
                double h = ent.getHeight();
                for (double f : new double[]{0.1, 0.5, 0.9}) {
                    if (!blocked(probe, x, y, z, el.getX(), el.getY() + h * f, el.getZ())) visible++;
                }
                seen = visible / 3.0;
            }
            double impact = (1.0 - dist) * seen;
            if (impact <= 0.0) continue;

            if (ent instanceof LivingEntity le) {
                if (src == null) {
                    DamageSource.Builder b = DamageSource.builder(
                            igniter instanceof Player ? DamageType.PLAYER_EXPLOSION : DamageType.EXPLOSION)
                            .withDamageLocation(center);
                    if (igniter != null) b.withCausingEntity(igniter);
                    src = b.build();
                }
                le.damage((int) ((impact * impact + impact) / 2.0 * 7.0 * r + 1.0), src);
            }
            if (ent instanceof Player p && p.getGameMode() == GameMode.CREATIVE) continue;
            Vector nv = ent.getVelocity().add(new Vector(dx / len, dy / len, dz / len).multiply(impact));
            double mv = s.maxVelocity;
            if (mv > 0) {
                double l = nv.length();
                if (l > mv) nv.multiply(mv / l);
            }
            ent.setVelocity(nv);
        }
    }

    private static boolean blocked(FoliaProbe p, double x, double y, double z, double tx, double ty, double tz) {
        double dx = tx - x, dy = ty - y, dz = tz - z;
        int steps = (int) (Math.sqrt(dx * dx + dy * dy + dz * dz) / 0.5);
        for (int i = 1; i < steps; i++) {
            double t = (double) i / steps;
            if (p.solid((int) Math.floor(x + dx * t), (int) Math.floor(y + dy * t), (int) Math.floor(z + dz * t))) {
                return true;
            }
        }
        return false;
    }

    // ---- blok kaldırma: bölge zamanlayıcısıyla dilimlenir ----

    private final class Pending {
        final World w;
        final long[] pos;
        final float dropChance;
        final Entity igniter;
        final Location center;
        int idx;

        Pending(World w, long[] pos, float dropChance, Entity igniter, Location center) {
            this.w = w;
            this.pos = pos;
            this.dropChance = dropChance;
            this.igniter = igniter;
            this.center = center;
        }

        void run() {
            long deadline = System.nanoTime() + s.tickBudgetMs * 1_000_000L;
            Map<DropKey, DropAgg> drops = new HashMap<>();
            int n = 0;
            while (idx < pos.length && n < s.blocksPerTick) {
                if ((n & 255) == 255 && System.nanoTime() > deadline) break;
                long p = pos[idx++];
                n++;
                remove(ExplosionCore.unpackX(p), ExplosionCore.unpackY(p), ExplosionCore.unpackZ(p), drops);
            }
            flush(w, drops);
            if (idx < pos.length) {
                Bukkit.getRegionScheduler().runDelayed(plugin, center, t -> run(), 1L);
            }
        }

        private void remove(int x, int y, int z, Map<DropKey, DropAgg> drops) {
            int cx = x >> 4, cz = z >> 4;
            if (!Bukkit.isOwnedByCurrentRegion(w, cx, cz)) { // bölge değişmiş: sahibine devret
                Bukkit.getRegionScheduler().execute(plugin, w, cx, cz, () -> {
                    Map<DropKey, DropAgg> d = new HashMap<>();
                    remove(x, y, z, d);
                    flush(w, d);
                });
                return;
            }
            if (!w.isChunkLoaded(cx, cz)) return;
            Block b = w.getBlockAt(x, y, z);
            Material m = b.getType();
            if (m.isAir()) return;
            removedBlocks.incrementAndGet();

            if (m == Material.TNT) {
                b.setType(Material.AIR, needsPhysics(x, y, z));
                Location l = new Location(w, x + 0.5, y, z + 0.5);
                w.spawn(l, TNTPrimed.class, t -> {
                    t.setFuseTicks(10 + ThreadLocalRandom.current().nextInt(20));
                    if (igniter != null) t.setSource(igniter);
                });
                return;
            }
            if (b.getState(false) instanceof Container) {
                b.breakNaturally();
                return;
            }
            if (dropChance > 0f && ThreadLocalRandom.current().nextFloat() < dropChance) {
                for (ItemStack it : b.getDrops()) {
                    if (it == null || it.getType().isAir()) continue;
                    if (!s.mergeDrops || it.hasItemMeta()) {
                        w.dropItem(new Location(w, x + 0.5, y + 0.5, z + 0.5), it);
                        continue;
                    }
                    DropKey key = new DropKey(it.getType(), ExplosionCore.pack(x >> 3, y >> 3, z >> 3));
                    drops.computeIfAbsent(key, k -> new DropAgg(new Location(w, x + 0.5, y + 0.5, z + 0.5))).amount += it.getAmount();
                }
            }
            b.setType(Material.AIR, needsPhysics(x, y, z));
        }

        /** Yalnızca yerinde kalan komşusu olan (krater yüzeyi) bloklar fizik güncellemesi yollar. */
        private boolean needsPhysics(int x, int y, int z) {
            for (int i = 0; i < 6; i++) {
                int nx = x + DX[i], ny = y + DY[i], nz = z + DZ[i];
                if (ny < w.getMinHeight() || ny >= w.getMaxHeight()) continue;
                if (!Bukkit.isOwnedByCurrentRegion(w, nx >> 4, nz >> 4) || !w.isChunkLoaded(nx >> 4, nz >> 4)) continue;
                if (!w.getType(nx, ny, nz).isAir()) return true;
            }
            return false;
        }
    }

    private static void flush(World w, Map<DropKey, DropAgg> drops) {
        for (Map.Entry<DropKey, DropAgg> en : drops.entrySet()) {
            Material m = en.getKey().mat();
            int max = Math.max(1, m.getMaxStackSize());
            int left = en.getValue().amount;
            while (left > 0) {
                int n = Math.min(max, left);
                w.dropItem(en.getValue().loc, new ItemStack(m, n));
                left -= n;
            }
        }
        drops.clear();
    }
}
