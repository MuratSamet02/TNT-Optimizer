package dev.tntoptimizer.core;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Aynı tick'te birbirine yakın patlamaları (aynı dünya, benzer güç) tek gruba toplar. */
public final class ExplosionGrouper {

    public static final class Group {
        public Object scope;
        public double x, y, z;
        public float power;
        public int k;
        public boolean fire;
        public Object tag;
        private double sx, sy, sz;
    }

    private record Key(Object scope, int cx, int cy, int cz, int pk) {}

    private final Map<Key, Group> map = new LinkedHashMap<>();

    public int size() {
        return map.size();
    }

    public void add(Object scope, double x, double y, double z, float power, int k, boolean fire,
                    Object tag, double cell) {
        double c = Math.max(0.25, cell);
        Key key = new Key(scope, (int) Math.floor(x / c), (int) Math.floor(y / c), (int) Math.floor(z / c),
                Math.round(power * 4f));
        Group g = map.get(key);
        if (g == null) {
            g = new Group();
            g.scope = scope;
            g.power = power;
            g.tag = tag;
            map.put(key, g);
        }
        g.k += k;
        g.fire |= fire;
        g.sx += x * k;
        g.sy += y * k;
        g.sz += z * k;
    }

    /** Merkezleri ağırlıklı ortalama olarak hesaplayıp grupları verir. */
    public List<Group> groups() {
        List<Group> out = new ArrayList<>(map.values());
        for (Group g : out) {
            g.x = g.sx / g.k;
            g.y = g.sy / g.k;
            g.z = g.sz / g.k;
        }
        return out;
    }

    public void clear() {
        map.clear();
    }
}
