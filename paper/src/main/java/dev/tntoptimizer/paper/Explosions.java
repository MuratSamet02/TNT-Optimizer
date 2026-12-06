package dev.tntoptimizer.paper;

import dev.tntoptimizer.core.CoreStats;
import dev.tntoptimizer.core.ExplosionCore;
import dev.tntoptimizer.core.LongSet;
import dev.tntoptimizer.core.Rnd;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Container;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.entity.minecart.ExplosiveMinecart;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Hızlı patlama motoru.
 * - ExplosionPrimeEvent'te vanilla hesaplamasını devralır, HİÇBİR patlamayı iptal etmez.
 * - Blokları çekirdekle hesaplar, kaldırmayı tick'lere yayar (dev patlamalar sunucuyu dondurmaz).
 * - İsteğe bağlı: tick başına patlama bütçesi (fazlası sonraki tick'e ertelenir).
 */
public final class Explosions implements Listener {

    private record Job(World world, double x, double y, double z, float power, boolean fire,
                       Entity igniter, Entity source) {}

    private record DropKey(World world, Material mat, long cell) {}

    private static final class DropAgg {
        final Location loc;
        int amount;
        DropAgg(Location loc) { this.loc = loc; }
    }

    private final PaperSettings s;
    private final Map<UUID, LongSet> overlays = new HashMap<>();
    private final ArrayDeque<Pending> queue = new ArrayDeque<>();
    private final ArrayDeque<Job> deferred = new ArrayDeque<>();
    private final Map<DropKey, DropAgg> drops = new HashMap<>();
    private final Rnd rnd = () -> ThreadLocalRandom.current().nextFloat();
    private final Random random = new Random();
    private final Boolean[] containerFlag = new Boolean[Material.values().length];

    private boolean inVanilla;
    private int explodedThisTick;
    private int effectsThisTick;

    public long fastCount;
    public long deferredCount;
    public long removedBlocks;

    public Explosions(PaperSettings s) {
        this.s = s;
    }

    public int queueSize() {
        return queue.size();
    }

    public int deferredSize() {
        return deferred.size();
    }

    public void resetStats() {
        fastCount = 0;
        deferredCount = 0;
        removedBlocks = 0;
        CoreStats.reset();
    }

    private static boolean isTnt(Entity e) {
        return e instanceof TNTPrimed || e instanceof ExplosiveMinecart;
    }

    // ------------------------------------------------------------------ olay

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPrime(ExplosionPrimeEvent e) {
        if (inVanilla || !s.enabled) return;
        Entity ent = e.getEntity();
        if (s.tntOnly && !isTnt(ent)) return;
        if (!s.engine && s.explosionsPerTick == 0) return;

        boolean over = s.explosionsPerTick > 0 && ++explodedThisTick > s.explosionsPerTick;
        if (!s.engine && !over) return; // vanilla devam etsin

        Location l = ent.getLocation();
        Entity igniter = ent instanceof TNTPrimed t ? t.getSource() : null;
        Job job = new Job(l.getWorld(), l.getX(), l.getY() + 0.06125, l.getZ(),
                e.getRadius(), e.getFire() || s.fire, igniter, ent);

        e.setCancelled(true); // vanilla hesaplama yapılmasın; patlamayı biz gerçekleştiriyoruz
        if (over) {
            deferred.add(job);
            deferredCount++;
        } else {
            run(job);
        }
    }

    // ------------------------------------------------------------------ tick

    public void tick() {
        explodedThisTick = 0;
        effectsThisTick = 0;

        int budget = s.explosionsPerTick > 0 ? s.explosionsPerTick : Integer.MAX_VALUE;
        while (!deferred.isEmpty() && explodedThisTick < budget) {
            explodedThisTick++;
            run(deferred.poll());
        }

        int blocks = s.blocksPerTick;
        while (blocks > 0 && !queue.isEmpty()) {
            Pending p = queue.peek();
            blocks -= p.process(blocks);
            if (p.done()) {
                p.finish();
                queue.poll();
            }
        }
        flushDrops();
        if (queue.isEmpty()) {
            for (LongSet o : overlays.values()) o.clear();
        }
    }

    /** Eklenti kapanırken bekleyen her şeyi hemen uygula. */
    public void flushAll() {
        while (!deferred.isEmpty()) run(deferred.poll());
        while (!queue.isEmpty()) {
            Pending p = queue.poll();
            p.process(Integer.MAX_VALUE);
            p.finish();
        }
        flushDrops();
        overlays.clear();
    }

    // ------------------------------------------------------------------ patlama

    private void run(Job j) {
        if (s.engine) fast(j);
        else vanilla(j);
    }

    private void vanilla(Job j) {
        inVanilla = true;
        try {
            j.world().createExplosion(j.igniter(), new Location(j.world(), j.x(), j.y(), j.z()),
                    j.power(), j.fire(), true);
        } finally {
            inVanilla = false;
        }
    }

    private void fast(Job j) {
        World w = j.world();
        LongSet overlay = overlays.computeIfAbsent(w.getUID(), k -> new LongSet());
        PaperProbe probe = new PaperProbe(w, overlay);

        LongSet set = ExplosionCore.compute(probe, j.x(), j.y(), j.z(), j.power(), j.fire(), rnd, s.params());
        if (set == null) { // algoritma VANILLA
            vanilla(j);
            return;
        }
        fastCount++;
        long[] all = set.toArray();
        Location center = new Location(w, j.x(), j.y(), j.z());

        // Havadaki konumlar sadece yangın için tutulur
        long[] toBreak;
        float yield = 1.0f;
        if (EntityExplodeEvent.getHandlerList().getRegisteredListeners().length > 0) {
            List<Block> blocks = new ArrayList<>();
            for (long p : all) {
                Block b = w.getBlockAt(ExplosionCore.unpackX(p), ExplosionCore.unpackY(p), ExplosionCore.unpackZ(p));
                if (!b.getType().isAir()) blocks.add(b);
            }
            EntityExplodeEvent ev = PaperEvents.explode(j.source(), center, blocks, 1.0f);
            if (ev != null) {
                Bukkit.getPluginManager().callEvent(ev);
                if (ev.isCancelled()) return;
                blocks = ev.blockList();
                yield = ev.getYield();
            }
            toBreak = new long[blocks.size()];
            int i = 0;
            for (Block b : blocks) toBreak[i++] = ExplosionCore.pack(b.getX(), b.getY(), b.getZ());
        } else {
            toBreak = all;
        }

        if (s.damageEntities) hurtEntities(j, probe, center);

        // Kaldırılacak konumlar hemen "hava" sayılır: aynı tick'teki diğer patlamalar bunu görür.
        for (long p : toBreak) overlay.add(p);

        long[] fireSpots = null;
        if (j.fire()) {
            List<Long> f = new ArrayList<>();
            for (long p : all) {
                if (random.nextInt(3) == 0) f.add(p);
            }
            fireSpots = new long[f.size()];
            for (int i = 0; i < fireSpots.length; i++) fireSpots[i] = f.get(i);
        }
        float chance = Math.max(0f, Math.min(1f, yield)) * s.dropPercent / 100f;
        queue.add(new Pending(w, toBreak, fireSpots, chance, j.igniter()));

        if (effectsThisTick < s.effectsPerTick) {
            effectsThisTick++;
            w.playSound(center, Sound.ENTITY_GENERIC_EXPLODE, SoundCategory.BLOCKS, 4.0f,
                    0.7f + random.nextFloat() * 0.3f);
            w.spawnParticle(j.power() >= 2f ? Particle.EXPLOSION_EMITTER : Particle.EXPLOSION, center, 1);
        }
    }

    // ------------------------------------------------------------------ canlılar / itme

    private void hurtEntities(Job j, PaperProbe probe, Location center) {
        double r = j.power() * 2.0;
        World w = j.world();
        Collection<Entity> list = w.getNearbyEntities(
                new BoundingBox(j.x() - r, j.y() - r, j.z() - r, j.x() + r, j.y() + r, j.z() + r));
        DamageSource src = null;
        for (Entity ent : list) {
            if (ent == j.source() || !ent.isValid()) continue;
            if (ent instanceof Player p) {
                if (p.getGameMode() == org.bukkit.GameMode.SPECTATOR) continue;
            }
            Location el = ent.getLocation();
            double dist = Math.sqrt(el.distanceSquared(center)) / r;
            if (dist > 1.0) continue;

            double eyeY = el.getY() + (ent instanceof LivingEntity le ? le.getEyeHeight() : ent.getHeight() * 0.85);
            if (ent instanceof TNTPrimed) eyeY = el.getY();
            double dx = el.getX() - j.x(), dy = eyeY - j.y(), dz = el.getZ() - j.z();
            double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (len == 0.0) continue;

            double seen = (ent instanceof TNTPrimed) ? 1.0 : exposure(probe, j, ent);
            double impact = (1.0 - dist) * seen;
            if (impact <= 0.0) continue;

            if (ent instanceof LivingEntity le) {
                if (src == null) {
                    DamageSource.Builder b = DamageSource.builder(
                            j.igniter() instanceof Player ? DamageType.PLAYER_EXPLOSION : DamageType.EXPLOSION)
                            .withDamageLocation(center);
                    if (j.igniter() != null) b.withCausingEntity(j.igniter());
                    src = b.build();
                }
                double dmg = (int) ((impact * impact + impact) / 2.0 * 7.0 * r + 1.0);
                le.damage(dmg, src);
            }
            if (ent instanceof Player p && p.getGameMode() == org.bukkit.GameMode.CREATIVE) continue;
            Vector kb = new Vector(dx / len, dy / len, dz / len).multiply(impact);
            ent.setVelocity(ent.getVelocity().add(kb));
        }
    }

    private double exposure(PaperProbe probe, Job j, Entity ent) {
        Location el = ent.getLocation();
        double h = ent.getHeight();
        int visible = 0;
        for (double f : new double[]{0.1, 0.5, 0.9}) {
            if (!blocked(probe, j.x(), j.y(), j.z(), el.getX(), el.getY() + h * f, el.getZ())) visible++;
        }
        return visible / 3.0;
    }

    private static boolean blocked(PaperProbe p, double x, double y, double z, double tx, double ty, double tz) {
        double dx = tx - x, dy = ty - y, dz = tz - z;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        int steps = (int) (len / 0.5);
        for (int i = 1; i < steps; i++) {
            double t = (double) i / steps;
            if (p.solid((int) Math.floor(x + dx * t), (int) Math.floor(y + dy * t), (int) Math.floor(z + dz * t))) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------ blok kaldırma

    private final class Pending {
        final World w;
        final long[] pos;
        final long[] fire;
        final float dropChance;
        final Entity igniter;
        int idx;

        Pending(World w, long[] pos, long[] fire, float dropChance, Entity igniter) {
            this.w = w;
            this.pos = pos;
            this.fire = fire;
            this.dropChance = dropChance;
            this.igniter = igniter;
        }

        boolean done() {
            return idx >= pos.length;
        }

        int process(int max) {
            int n = 0;
            while (idx < pos.length && n < max) {
                long p = pos[idx++];
                n++;
                removeBlock(this, ExplosionCore.unpackX(p), ExplosionCore.unpackY(p), ExplosionCore.unpackZ(p));
            }
            return n;
        }

        void finish() {
            if (fire == null) return;
            for (long p : fire) {
                Block b = w.getBlockAt(ExplosionCore.unpackX(p), ExplosionCore.unpackY(p), ExplosionCore.unpackZ(p));
                if (b.getType().isAir() && b.getRelative(BlockFace.DOWN).getType().isSolid()) {
                    b.setType(Material.FIRE, false);
                }
            }
        }
    }

    private boolean isContainer(Block b, Material m) {
        int o = m.ordinal();
        Boolean f = containerFlag[o];
        if (f == null) {
            f = b.getState(false) instanceof Container;
            containerFlag[o] = f;
        }
        return f;
    }

    private void removeBlock(Pending p, int x, int y, int z) {
        Block b = p.w.getBlockAt(x, y, z);
        Material m = b.getType();
        if (m.isAir()) return;
        removedBlocks++;

        if (m == Material.TNT) { // zincirleme TNT
            b.setType(Material.AIR, false);
            Location l = new Location(p.w, x + 0.5, y, z + 0.5);
            p.w.spawn(l, TNTPrimed.class, t -> {
                t.setFuseTicks(10 + random.nextInt(20));
                if (p.igniter != null) t.setSource(p.igniter);
            });
            return;
        }
        if (isContainer(b, m)) { // sandık vb.: içindekiler dökülsün
            b.breakNaturally();
            return;
        }
        if (p.dropChance > 0f && random.nextFloat() < p.dropChance) collectDrops(p.w, b, x, y, z);
        b.setType(Material.AIR, false);
    }

    private void collectDrops(World w, Block b, int x, int y, int z) {
        for (ItemStack it : b.getDrops()) {
            if (it == null || it.getType().isAir()) continue;
            if (!s.mergeDrops || it.hasItemMeta()) {
                w.dropItem(new Location(w, x + 0.5, y + 0.5, z + 0.5), it);
                continue;
            }
            DropKey key = new DropKey(w, it.getType(), ExplosionCore.pack(x >> 3, y >> 3, z >> 3));
            DropAgg agg = drops.computeIfAbsent(key, k -> new DropAgg(new Location(w, x + 0.5, y + 0.5, z + 0.5)));
            agg.amount += it.getAmount();
        }
    }

    private void flushDrops() {
        if (drops.isEmpty()) return;
        for (Map.Entry<DropKey, DropAgg> en : drops.entrySet()) {
            Material m = en.getKey().mat();
            int max = Math.max(1, m.getMaxStackSize());
            int left = en.getValue().amount;
            while (left > 0) {
                int n = Math.min(max, left);
                en.getKey().world().dropItem(en.getValue().loc, new ItemStack(m, n));
                left -= n;
            }
        }
        drops.clear();
    }
}
