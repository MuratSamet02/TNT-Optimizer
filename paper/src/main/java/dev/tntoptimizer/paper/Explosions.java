package dev.tntoptimizer.paper;

import dev.tntoptimizer.core.AdaptiveController;
import dev.tntoptimizer.core.CoreStats;
import dev.tntoptimizer.core.ExplosionCore;
import dev.tntoptimizer.core.ExplosionGrouper;
import dev.tntoptimizer.core.LongSet;
import dev.tntoptimizer.core.Rnd;
import dev.tntoptimizer.core.StackedExplosion;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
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
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Hızlı patlama motoru.
 *
 * 1) Hiçbir patlama iptal edilmez; vanilla hesabının yerine çekirdek algoritma çalışır.
 * 2) Özdeş TNT'ler (aynı konum/hız/fitil) tek entity'de birleşir; patlarken k kat etki uygulanır.
 * 3) Aynı tick'te patlama sayısı eşiği aşarsa fazlası yakın olanlarla gruplanır ve sonraki tick'in
 *    başında "yığın patlama" olarak hesaplanır. Az patlamada vanilla yolu aynen çalışır.
 * 4) Sunucu yorulunca (TPS düşünce) eşikler/bütçeler otomatik sertleşir, rahatlayınca geri döner.
 */
public final class Explosions implements Listener {

    private record Job(World world, double x, double y, double z, float power, boolean fire,
                       Entity igniter, Entity source, int k) {}

    /** Aynı patlamada birebir aynı konum+boydaki entity'ler (üst üste yığılmış mob/eşya) için maruz kalma önbelleği anahtarı. */
    private record ExpKey(double x, double y, double z, double h) {}

    private record DropKey(World world, Material mat, long cell) {}

    private record MKey(World w, double x, double y, double z, double vx, double vy, double vz,
                        int fuse, float yield, boolean inc, Entity src) {}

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

    private final AdaptiveController controller = new AdaptiveController(0.15f);
    private final ExplosionGrouper grouper = new ExplosionGrouper();
    private final ArrayDeque<ExplosionGrouper.Group> groupQueue = new ArrayDeque<>();
    private final Set<TNTPrimed> tracked = new LinkedHashSet<>();
    /** API ile eklenen konum muafiyetleri (örn. bölge koruma bayrağı). */
    final java.util.concurrent.CopyOnWriteArrayList<java.util.function.Predicate<Location>> exemptions = new java.util.concurrent.CopyOnWriteArrayList<>();
    private final Map<UUID, Integer> extra = new HashMap<>();

    private boolean inVanilla;
    private int explodedThisTick;
    private int effectsThisTick;
    private long lastTickNanos;
    private long tickCounter;

    public long fastCount;
    public long deferredCount;
    public long removedBlocks;
    public long mergedCount;
    public long groupedCount;
    public double lastTickMs;
    public double maxTickMs;
    public double maxRunMs;

    public Explosions(PaperSettings s) {
        this.s = s;
    }

    public int queueSize() { return queue.size(); }
    public int deferredSize() { return deferred.size(); }
    public int trackedTnt() { return tracked.size(); }
    public int groupQueueSize() { return groupQueue.size() + grouper.size(); }
    public float scale() { return s.adaptive ? controller.scale() : 1f; }
    public double tps() { return controller.tps(); }

    public void resetStats() {
        fastCount = 0;
        deferredCount = 0;
        removedBlocks = 0;
        mergedCount = 0;
        groupedCount = 0;
        lastTickMs = 0;
        maxTickMs = 0;
        maxRunMs = 0;
        CoreStats.reset();
    }

    private static boolean isTnt(Entity e) {
        return e instanceof TNTPrimed || e instanceof ExplosiveMinecart;
    }

    // ---- uyumlu (adaptif) değerler ----

    private int denseLimit() {
        return Math.max(1, Math.round(s.denseThreshold * scale()));
    }

    private double cell() {
        return s.groupCell + (4.0 - s.groupCell) * (1.0 - scale()) * 0.8;
    }

    private int blocksBudget() {
        return Math.max(2000, (int) (s.blocksPerTick * (0.35 + 0.65 * scale())));
    }

    private int effectsBudget() {
        if (s.effectsPerTick == 0) return 0;
        return Math.max(1, Math.round(s.effectsPerTick * scale()));
    }

    // ---- olaylar ----

    /** Muaf dünya veya `tntoptimizer.bypass` yetkili oyuncunun tutuşturduğu TNT: tamamen vanilla yolu. */
    private boolean exempt(Entity ent) {
        if (!s.worldActive(ent.getWorld())) return true;
        if (ent instanceof TNTPrimed t && t.getSource() instanceof Player p && p.hasPermission("tntoptimizer.bypass")) return true;
        if (!exemptions.isEmpty()) {
            Location l = ent.getLocation();
            for (java.util.function.Predicate<Location> x : exemptions) {
                try {
                    if (x.test(l)) return true;
                } catch (Throwable ignored) {
                    // hatalı üçüncü taraf muafiyeti motoru bozmasın
                }
            }
        }
        return false;
    }

    @EventHandler(ignoreCancelled = true)
    public void onSpawn(EntitySpawnEvent e) {
        if (s.enabled && s.engine && s.mergeTnt && e.getEntity() instanceof TNTPrimed t && !exempt(t)) tracked.add(t);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPrime(ExplosionPrimeEvent e) {
        if (inVanilla || !s.enabled) return;
        Entity ent = e.getEntity();
        if (s.tntOnly && !isTnt(ent)) return;
        if (exempt(ent)) {
            if (ent instanceof TNTPrimed t) tracked.remove(t);
            return; // vanilla devam etsin
        }

        int k = 1;
        if (ent instanceof TNTPrimed t) {
            tracked.remove(t);
            Integer ex = extra.remove(t.getUniqueId());
            if (ex != null) k += ex;
        }
        if (!s.engine && s.explosionsPerTick == 0) return;

        explodedThisTick++;
        boolean over = s.explosionsPerTick > 0 && explodedThisTick > s.explosionsPerTick;
        boolean dense = s.engine && s.denseGrouping && explodedThisTick > denseLimit();
        if (!s.engine && !over) return; // vanilla devam etsin

        Location l = ent.getLocation();
        Entity igniter = ent instanceof TNTPrimed t2 ? t2.getSource() : null;
        Job job = new Job(l.getWorld(), l.getX(), l.getY() + 0.06125, l.getZ(),
                e.getRadius(), e.getFire() || s.fire, igniter, ent, k);

        e.setCancelled(true); // vanilla hesaplama yapılmasın; patlamayı biz gerçekleştiriyoruz
        if (over) {
            deferred.add(job);
            deferredCount++;
        } else if (dense) {
            grouper.add(job.world(), job.x(), job.y(), job.z(), job.power(), job.k(), job.fire(),
                    new Entity[]{igniter, ent}, cell());
            groupedCount++;
        } else {
            run(job);
        }
    }

    // ---- tick ----

    public void tick() {
        long start = System.nanoTime();
        if (lastTickNanos != 0) controller.onTickInterval((start - lastTickNanos) / 1e6);
        lastTickNanos = start;
        tickCounter++;
        explodedThisTick = 0;
        effectsThisTick = 0;

        // Bir tick'in toplam süresi sınırlıdır: sunucu ana thread'i uzun süre takılmasın (zaman aşımı/atılma riski).
        long budget = (long) (s.tickBudgetMs * (0.4 + 0.6 * scale()) * 1_000_000.0);
        long explodeDeadline = start + budget * 6 / 10;
        long deadline = start + budget;

        if (grouper.size() > 0) {
            groupQueue.addAll(grouper.groups());
            grouper.clear();
        }
        boolean first = true;
        while (!groupQueue.isEmpty() && (first || System.nanoTime() < explodeDeadline)) {
            first = false;
            ExplosionGrouper.Group g = groupQueue.poll();
            Entity[] tag = (Entity[]) g.tag;
            run(new Job((World) g.scope, g.x, g.y, g.z, g.power, g.fire, tag[0], tag[1], g.k));
        }

        int cap = s.explosionsPerTick > 0 ? s.explosionsPerTick : Integer.MAX_VALUE;
        while (!deferred.isEmpty() && explodedThisTick < cap && System.nanoTime() < explodeDeadline) {
            explodedThisTick++;
            run(deferred.poll());
        }

        mergeScan();

        int blocks = blocksBudget();
        int done = 0;
        while (blocks > 0 && !queue.isEmpty()) {
            if (done >= 512 && System.nanoTime() >= deadline) break; // her tick en az biraz ilerle
            Pending p = queue.peek();
            int n = p.process(Math.min(blocks, 256));
            blocks -= n;
            done += n;
            if (p.done()) {
                p.finish();
                queue.poll();
            }
        }
        flushDrops();
        if (queue.isEmpty()) {
            for (LongSet o : overlays.values()) o.clear();
        }

        double ms = (System.nanoTime() - start) / 1e6;
        lastTickMs = ms;
        if (ms > maxTickMs) maxTickMs = ms;
    }

    public void flushAll() {
        groupQueue.addAll(grouper.groups());
        grouper.clear();
        while (!groupQueue.isEmpty()) {
            ExplosionGrouper.Group g = groupQueue.poll();
            Entity[] tag = (Entity[]) g.tag;
            run(new Job((World) g.scope, g.x, g.y, g.z, g.power, g.fire, tag[0], tag[1], g.k));
        }
        while (!deferred.isEmpty()) run(deferred.poll());
        while (!queue.isEmpty()) {
            Pending p = queue.poll();
            p.process(Integer.MAX_VALUE);
            p.finish();
        }
        flushDrops();
        overlays.clear();
    }

    // ---- özdeş TNT birleştirme ----

    private void mergeScan() {
        if (!s.enabled || !s.engine || !s.mergeTnt) return;
        if (tickCounter % 200 == 0) tracked.removeIf(t -> !t.isValid());
        if (tracked.size() < s.mergeMin || (tickCounter & 1) != 0) return;

        Map<MKey, TNTPrimed> seen = new HashMap<>(tracked.size() * 2);
        Iterator<TNTPrimed> it = tracked.iterator();
        while (it.hasNext()) {
            TNTPrimed t = it.next();
            if (!t.isValid()) {
                it.remove();
                extra.remove(t.getUniqueId());
                continue;
            }
            Location l = t.getLocation();
            Vector v = t.getVelocity();
            MKey key = new MKey(l.getWorld(), l.getX(), l.getY(), l.getZ(), v.getX(), v.getY(), v.getZ(),
                    t.getFuseTicks(), t.getYield(), t.isIncendiary(), t.getSource());
            TNTPrimed keep = seen.putIfAbsent(key, t);
            if (keep != null) {
                int add = 1 + extra.getOrDefault(t.getUniqueId(), 0);
                extra.merge(keep.getUniqueId(), add, Integer::sum);
                extra.remove(t.getUniqueId());
                it.remove();
                t.remove();
                mergedCount++;
            }
        }
    }

    // ---- patlama ----

    private void run(Job j) {
        long t0 = System.nanoTime();
        if (s.engine) fast(j);
        else vanilla(j);
        double ms = (System.nanoTime() - t0) / 1e6;
        if (ms > maxRunMs) maxRunMs = ms;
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

        LongSet set = StackedExplosion.compute(probe, j.x(), j.y(), j.z(), j.power(), j.k(), j.fire(),
                rnd, s.params());
        if (set == null) { // algoritma VANILLA
            vanilla(j);
            return;
        }
        fastCount++;
        long[] all = set.toArray();
        Location center = new Location(w, j.x(), j.y(), j.z());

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
        float y0 = Math.max(0f, Math.min(1f, yield));
        if (s.respectGamerules) {
            if (!GameRuleCompat.blockDrops(w)) y0 = 0f; // doTileDrops / blockDrops kapalı
            else if (isTnt(j.source()) && GameRuleCompat.tntDropDecay(w) && j.power() > 1f) y0 = Math.min(y0, 1f / j.power());
        }
        float chance = y0 * s.dropPercent / 100f;
        queue.add(new Pending(w, toBreak, fireSpots, chance, j.igniter()));

        if (effectsThisTick < effectsBudget()) {
            effectsThisTick++;
            w.playSound(center, Sound.ENTITY_GENERIC_EXPLODE, SoundCategory.BLOCKS, 4.0f,
                    0.7f + random.nextFloat() * 0.3f);
            w.spawnParticle(j.power() >= 2f ? Particle.EXPLOSION_EMITTER : Particle.EXPLOSION, center, 1);
        }
    }

    // ---- canlılar / itme ----

    private void hurtEntities(Job j, PaperProbe probe, Location center) {
        double r = j.power() * 2.0;
        World w = j.world();
        Collection<Entity> list = w.getNearbyEntities(
                new BoundingBox(j.x() - r, j.y() - r, j.z() - r, j.x() + r, j.y() + r, j.z() + r));
        DamageSource src = null;
        Map<ExpKey, Double> expCache = list.size() >= 8 ? new HashMap<>() : null; // yalnızca kalabalıkta
        for (Entity ent : list) {
            if (ent == j.source() || !ent.isValid()) continue;
            if (ent instanceof Hanging || ent instanceof Display || ent instanceof Marker || ent instanceof Interaction) continue;
            if (ent instanceof Player p && p.getGameMode() == GameMode.SPECTATOR) continue;
            Location el = ent.getLocation();
            double dist = Math.sqrt(el.distanceSquared(center)) / r;
            if (dist > 1.0) continue;

            double eyeY = el.getY() + (ent instanceof LivingEntity le ? le.getEyeHeight() : ent.getHeight() * 0.85);
            if (ent instanceof TNTPrimed) eyeY = el.getY();
            double dx = el.getX() - j.x(), dy = eyeY - j.y(), dz = el.getZ() - j.z();
            double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (len == 0.0) continue;

            double seen;
            if (ent instanceof TNTPrimed) {
                seen = 1.0;
            } else if (expCache == null) {
                seen = exposure(probe, j, ent);
            } else { // birebir aynı konum ve boy => ışın sonucu da birebir aynı (sonuç değişmez)
                seen = expCache.computeIfAbsent(new ExpKey(el.getX(), el.getY(), el.getZ(), ent.getHeight()),
                        k -> exposure(probe, j, ent));
            }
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
                // Vanilla'da aynı tick'teki ardışık patlamalarda dokunulmazlık yüzünden yalnızca 1 hasar işler.
                double dmg = (int) ((impact * impact + impact) / 2.0 * 7.0 * r + 1.0);
                le.damage(dmg, src);
            }
            if (ent instanceof Player p && p.getGameMode() == GameMode.CREATIVE) continue;
            // k patlama = k kat itme (vanilla'da her patlama itmeyi üst üste ekler)
            Vector kb = new Vector(dx / len, dy / len, dz / len).multiply(impact * j.k());
            if (!Double.isFinite(kb.getX()) || !Double.isFinite(kb.getY()) || !Double.isFinite(kb.getZ())) continue;
            Vector nv = ent.getVelocity().add(kb);
            double mv = s.maxVelocity;
            if (mv > 0) { // aşırı büyük hız oyuncuyu/entity'yi haritanın uzağına fırlatıp ağı ve chunk yüklemeyi boğabilir
                double l = nv.length();
                if (l > mv) nv.multiply(mv / l);
            }
            ent.setVelocity(nv);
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

    // ---- blok kaldırma ----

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

    private static final int[] DX = {1, -1, 0, 0, 0, 0};
    private static final int[] DY = {0, 0, 1, -1, 0, 0};
    private static final int[] DZ = {0, 0, 0, 0, 1, -1};

    /**
     * Vanilla patlama blokları fizik güncellemesiyle kaldırır (kum düşer, sıvı akar, meşale düşer).
     * Maliyeti düşük tutmak için yalnızca yerinde KALAN bir komşusu olan (krater yüzeyi) bloklar güncelleme yollar.
     */
    private boolean needsPhysics(World w, int x, int y, int z) {
        LongSet ov = overlays.get(w.getUID());
        for (int i = 0; i < 6; i++) {
            int nx = x + DX[i], ny = y + DY[i], nz = z + DZ[i];
            if (ov != null && ov.contains(ExplosionCore.pack(nx, ny, nz))) continue; // o da kaldırılacak
            if (ny < w.getMinHeight() || ny >= w.getMaxHeight()) continue;
            if (!w.isChunkLoaded(nx >> 4, nz >> 4)) continue;
            if (!w.getType(nx, ny, nz).isAir()) return true;
        }
        return false;
    }

    private void removeBlock(Pending p, int x, int y, int z) {
        if (!p.w.isChunkLoaded(x >> 4, z >> 4)) return; // arada boşaltılan chunk'ı zorla yükleme
        Block b = p.w.getBlockAt(x, y, z);
        Material m = b.getType();
        if (m.isAir()) return;
        removedBlocks++;

        if (m == Material.TNT) { // zincirleme TNT
            b.setType(Material.AIR, needsPhysics(p.w, x, y, z));
            Location l = new Location(p.w, x + 0.5, y, z + 0.5);
            p.w.spawn(l, TNTPrimed.class, t -> {
                t.setFuseTicks(10 + random.nextInt(20));
                if (p.igniter != null) t.setSource(p.igniter);
            });
            return;
        }
        if (isContainer(b, m)) {
            b.breakNaturally();
            return;
        }
        if (p.dropChance > 0f && random.nextFloat() < p.dropChance) collectDrops(p.w, b, x, y, z);
        b.setType(Material.AIR, needsPhysics(p.w, x, y, z));
    }

    private void collectDrops(World w, Block b, int x, int y, int z) {
        int shift = scale() < 0.5f ? 4 : 3; // yorgun sunucuda droplar daha geniş alanda birleşir
        for (ItemStack it : b.getDrops()) {
            if (it == null || it.getType().isAir()) continue;
            if (!s.mergeDrops || it.hasItemMeta()) {
                w.dropItem(new Location(w, x + 0.5, y + 0.5, z + 0.5), it);
                continue;
            }
            DropKey key = new DropKey(w, it.getType(), ExplosionCore.pack(x >> shift, y >> shift, z >> shift));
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
