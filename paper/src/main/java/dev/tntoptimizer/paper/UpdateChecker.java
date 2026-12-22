package dev.tntoptimizer.paper;

import dev.tntoptimizer.core.I18n;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * İsteğe bağlı güncelleme denetimi (config: update-check.enabled + update-check.repo = "sahip/depo").
 * GitHub releases API'sini ASENKRON sorgular; yalnızca log'a ve tntoptimizer.admin yetkililere bildirir.
 * Hiçbir şeyi indirmez veya kurmaz. Kapalıyken ağ isteği yapılmaz.
 */
final class UpdateChecker implements Listener {

    private static final Pattern TAG = Pattern.compile("\"tag_name\"\\s*:\\s*\"paper-v([0-9][0-9A-Za-z.\\-]*)\"");
    private static final Pattern REPO = Pattern.compile("[A-Za-z0-9._-]+/[A-Za-z0-9._-]+");

    private final JavaPlugin plugin;
    private final PaperSettings s;
    private volatile String latest; // yeni sürüm bulunduysa dolu
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();

    UpdateChecker(JavaPlugin plugin, PaperSettings s) {
        this.plugin = plugin;
        this.s = s;
    }

    void start() {
        if (!s.updateCheck || !REPO.matcher(s.updateRepo).matches()) return;
        // açılıştan 1 dk sonra, sonra 12 saatte bir (asenkron)
        plugin.getServer().getScheduler().runTaskTimerAsynchronously(plugin, this::check, 20L * 60, 20L * 3600 * 12);
    }

    private void check() {
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create("https://api.github.com/repos/" + s.updateRepo + "/releases?per_page=10"))
                    .timeout(Duration.ofSeconds(10))
                    .header("Accept", "application/vnd.github+json")
                    .header("User-Agent", "TNTOptimizer-UpdateCheck")
                    .GET().build();
            HttpResponse<String> r = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (r.statusCode() != 200) return;
            Matcher m = TAG.matcher(r.body());
            if (!m.find()) return;
            String remote = m.group(1);
            String current = plugin.getPluginMeta().getVersion();
            if (compare(remote, current) > 0 && !remote.equals(latest)) {
                latest = remote;
                plugin.getLogger().info(I18n.t(s.lang(java.util.Locale.getDefault()), "update.available", remote, current, url()));
            }
        } catch (Exception ignored) {
            // ağ yok / sınır aşıldı: sessizce vazgeç, sonraki denemede tekrar
        }
    }

    private String url() {
        return "https://github.com/" + s.updateRepo + "/releases";
    }

    /** Sayısal sürüm karşılaştırması (1.10.0 > 1.9.2); sayısal olmayan ekler yok sayılır. */
    static int compare(String a, String b) {
        String[] x = a.split("[.\\-]"), y = b.split("[.\\-]");
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            int p = i < x.length ? num(x[i]) : 0, q = i < y.length ? num(y[i]) : 0;
            if (p != q) return Integer.compare(p, q);
        }
        return 0;
    }

    private static int num(String t) {
        try {
            return Integer.parseInt(t);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        String v = latest;
        Player p = e.getPlayer();
        if (v == null || !p.hasPermission("tntoptimizer.admin")) return;
        I18n.Lang lang = s.lang(p.locale());
        p.sendMessage(Component.text(I18n.t(lang, "update.available", v, plugin.getPluginMeta().getVersion(), url()),
                NamedTextColor.YELLOW));
    }
}
