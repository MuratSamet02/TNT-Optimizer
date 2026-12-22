# Developer API and integrations

## Public API (Paper)

```java
TntOptimizerApi api = Bukkit.getServicesManager().load(TntOptimizerApi.class);
if (api != null) {
    float scale = api.getScale();          // 0.0-1.0 adaptive scale
    double tps = api.getTps();
    boolean on = api.isActive(world);      // enabled + world filter
    TntOptimizerApi.Stats st = api.getStats();
    api.addExemption(loc -> myRegionLookup(loc)); // true = vanilla path at that location
}
```

Interface: `dev.tntoptimizer.api.TntOptimizerApi` (in the Paper jar). Call from the main thread. Remove your exemption in `onDisable`.

## Optional add-on jar: `TNTOptimizer-Integrations-<version>.jar` (experimental)

Drop it next to the main jar. It needs `TNTOptimizer`; PlaceholderAPI and WorldGuard are optional.

### PlaceholderAPI
| Placeholder | Value |
|---|---|
| `%tntopt_scale%` | adaptive scale, percent |
| `%tntopt_tps%` | observed TPS |
| `%tntopt_fast%` | explosions computed by the fast engine |
| `%tntopt_grouped%` | grouped explosions |
| `%tntopt_merged%` | merged TNT |
| `%tntopt_deferred%` | deferred explosions |
| `%tntopt_removed%` | removed blocks |
| `%tntopt_queue%` | pending work (block queue + group queue + deferred) |
| `%tntopt_tracked%` | tracked TNT entities |

### WorldGuard flag `tnt-optimizer`
`/rg flag <region> tnt-optimizer deny` → TNT in that region uses the plain vanilla path (no merging, grouping or fast engine). Unset or `allow` = optimized. WorldGuard's own protection flags keep working through `EntityExplodeEvent`.

## Other per-world / per-player controls
- `worlds.mode` / `worlds.list` in `config.yml`, or `/tntopt worlds`.
- Permission `tntoptimizer.bypass` (default: nobody): TNT ignited by that player uses the vanilla path.
