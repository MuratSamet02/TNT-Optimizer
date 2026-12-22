![Banner](./banner.png)   
<a id="top"></a>
<div align="center">

# 💥 TNT Optimizer

Minecraft Java **26.1.2** · Java **25** · Paper & Fabric

🌐 [English](#en) · [Türkçe](#tr) · [Deutsch](#de) · [Español](#es) · [Русский](#ru)

[Releases](../../releases) · [Issues](../../issues)

</div>

---

<a id="en"></a>

## English

**Fast explosion engine for huge TNT blasts — Paper plugin & Fabric mod**

### ✨ Features

- ⚡ **Fast explosion calculation:** replaces vanilla's 1352-ray calculation with algorithms that read far fewer blocks.
- 💣 **No explosion is ever cancelled:** every TNT still explodes. Optionally (Paper) overload is deferred, never deleted.
- 🧱 **Identical TNT merging:** TNT with the same position, velocity and fuse becomes one entity (exact result).
- 📚 **Stacked explosions:** k identical blasts are computed in one pass, giving the same crater as k separate blasts (WAVEFRONT).
- 🌋 **Dense explosion grouping (Paper):** when many blasts happen in one tick, nearby ones are grouped and computed together.
- 🤖 **Adaptive:** gets stricter when TPS drops and relaxes when the server recovers.
- ⏱️ **Time-budgeted:** huge blasts are spread over a few ticks so the main thread doesn't stall.
- 🖥️ **In-game settings:** `/tntopt` GUI on Paper, **Mod Menu** screen on Fabric.
- 🎮 **Client FPS help (Fabric):** limits explosion particles and rendered TNT.
- 🧩 Fabric API is **not required**. Mod Menu is optional.
- 🌍 **Multilingual:** English, Türkçe, Deutsch, Español, Русский. Paper/Folia: `language` setting (or `auto` = each player's client language); the mods follow the Minecraft language.

### 📦 Download

Two separate builds are published on the [Releases](../../releases) page:

| Edition | File | Install into |
|---|---|---|
| **Paper** | `TNTOptimizer-Paper-x.y.z.jar` | server `plugins/` folder |
| **Fabric** | `TNTOptimizer-Fabric-x.y.z.jar` | `mods/` folder (server or client) |

> Experimental builds (Paper/Fabric 1.21.x, Folia, NeoForge and Forge 26.1.2) may be attached to the releases; they are not verified yet. Folia is a reduced build: no GUI, grouping, merging or adaptation.

### 🔧 Installation

**Paper**
1. Put the jar into `plugins/` and start the server.
2. In game, run `/tntopt` to open the settings menu.

**Fabric**
1. Install Fabric Loader (0.18.4+) and put the jar into `mods/`.
2. On the client, install [Mod Menu](https://modrinth.com/mod/modmenu) for the settings screen.
3. On a dedicated server, edit `config/tntoptimizer.json`.

> The Paper build is written for **Paper** only. Spigot/Bukkit is not supported.

### 🧠 How it works

| Algorithm | Description |
|---|---|
| **AUTO** | Uses WAVEFRONT for power ≤ 5, RAY_CACHE for larger blasts *(default)* |
| **WAVEFRONT** | Energy spreads block by block, each block is read once. Fastest for small blasts; the crater is similar to vanilla but not identical |
| **RAY_CACHE** | Same ray logic as vanilla, repeated reads are skipped. Crater is **identical to vanilla** |
| **VANILLA** | Changes nothing |

In an internal test (flat terrain, power 4) world reads dropped from about **10,000 to 610**. Real server results depend on hardware, map and TNT count — we recommend comparing before/after with [spark](https://spark.lucko.me/).

**Paper only:** block removal is time-budgeted and spread over ticks, drops are merged, sounds and particles are limited, dense blasts are grouped.
**Fabric only:** vanilla explosion code still runs; only "which blocks are affected" is replaced (plus identical-TNT merging). On any error the mod falls back to vanilla.

### ⚙️ Settings

#### Paper — `/tntopt`

| Command | Description |
|---|---|
| `/tntopt` | Opens the settings menu |
| `/tntopt reload` | Reloads `config.yml` |
| `/tntopt stats` | Shows statistics |
| `/tntopt debug` | Diagnostics: tick times, queues, TPS |
| `/tntopt preset <name>` | Applies a preset: `vanilla`, `balanced`, `performance`, `lowend` |
| `/tntopt bench [power] [runs]` (console: `bench <world> <x> <y> <z> [power] [runs]`) | Read-only benchmark at your position: vanilla-style vs our algorithms (time, world reads, crater) |
| `/tntopt lang <code>` | Sets the language (auto/en/tr/de/es/ru) |

Permission: `tntoptimizer.admin` (default: op)

| Setting | Default | Description |
|---|---|---|
| `enabled` | `true` | Master switch |
| `tnt-only` | `true` | TNT and TNT minecarts only |
| `engine` | `true` | Fast engine. Vanilla runs when off |
| `algorithm` | `AUTO` | AUTO / WAVEFRONT / RAY_CACHE / VANILLA |
| `auto-wavefront-max-power` | `5.0` | WAVEFRONT limit used by AUTO |
| `blocks-per-tick` | `20000` | Blocks removed per tick |
| `drop-percent` | `100` | Drop rate (%) |
| `merge-drops` | `true` | Drops fall as one stack |
| `explosions-per-tick` | `0` | Explosion budget per tick (0 = unlimited). Excess is deferred |
| `effects-per-tick` | `6` | Sounds/particles per tick |
| `adaptive` | `true` | Tightens grouping and budgets when TPS drops |
| `dense-grouping` | `true` | Group nearby blasts when too many happen in one tick |
| `dense-threshold` | `12` | Blasts per tick before grouping starts |
| `group-cell` | `1.5` | Grouping cell size in blocks (larger = stricter) |
| `merge-tnt` | `true` | Merge identical TNT into one entity |
| `merge-min` | `24` | Start scanning when this many TNT are tracked |
| `tick-time-budget-ms` | `12` | Max time the plugin may use per tick (ms) |
| `max-velocity` | `10.0` | Max velocity an explosion can give an entity (0 = off) |
| `metrics-plugin-id` | `0` | bStats plugin ID (0 = off, nothing is sent). Only effective in the bStats build; admins can disable via plugins/bStats/config.yml |
| `language` | `auto` | `auto` (each player's client language), `en`, `tr`, `de`, `es` or `ru` |

#### Fabric — Mod Menu or `config/tntoptimizer.json`

Algorithm, scope (TNT only / all explosions), AUTO limit, resistance factor, adaptive rays, automatic adaptation, identical TNT merging, client particle limit and distance, TNT render limit, budget and distance.

### ⚠️ Known differences

- **WAVEFRONT** craters differ slightly from vanilla and can be smaller in hard blocks (e.g. stone). Pick `RAY_CACHE` for vanilla-identical craters.
- **On Paper**, damage and knockback approximate vanilla's formula (no armor/enchantment effects). Test TNT-cannon builds on your server first.
- **On Fabric**, block removal still uses vanilla code, so very large blasts are not accelerated there.
- **Grouping (Paper)** computes dense blasts at the start of the next tick; below the threshold the vanilla path runs unchanged.
- **Fabric merging** applies at most 128 explosions per merged TNT (and about 30 ms per tick).
- **Gamerules (Paper):** the engine honors the block-drops rule (`doTileDrops`/`blockDrops`) and `tntExplosionDropDecay` (`respect-gamerules: true`); read via reflection, falls back to vanilla defaults if the API differs.
- **Integrations (experimental):** developer API (`TntOptimizerApi` via `ServicesManager`), optional add-on jar with PlaceholderAPI placeholders (`%tntopt_scale%`, `_tps`, `_fast`, …) and a WorldGuard flag `tnt-optimizer`; see `docs/API.md`.
- Other plugins/mods that change explosion code may conflict.

### ❓ FAQ

**Are explosions cancelled?** No. The Paper budget setting defers extra explosions to the next tick instead of deleting them.

**The crater differs from vanilla. What now?** Set `algorithm` to `RAY_CACHE`.

**Do I need it on the client too?** Not for a Fabric server. Install it on the client for the particle limit and the settings screen.

### 🛠️ Building

Requires JDK 25 and Gradle.

```bash
gradle :paper:build     # paper/build/libs/
gradle :fabric:build    # fabric/build/libs/
```

```
common/   shared fast explosion core (Minecraft-independent)
paper/    Paper plugin
fabric/   Fabric mod + Mod Menu screen
```

GitHub Actions creates separate **Paper** and **Fabric** releases on every push to `main`.

### 🐞 Reporting issues

Open an [issue](../../issues) with your Minecraft/Paper/Fabric version, the error log and your settings.

### 📄 License

MIT

[⬆ Back to top](#top)

---
<a id="tr"></a>

## Türkçe

**Dev TNT patlamaları için hızlı patlama motoru — Paper eklentisi ve Fabric modu**

### ✨ Özellikler

- ⚡ **Hızlı patlama hesabı:** Vanilla'nın 1352 ışınlı hesabı yerine çok daha az blok okuyan algoritmalar kullanır.
- 💣 **Hiçbir patlama iptal edilmez:** Tüm TNT'ler patlar. İstersen (Paper) aşırı yük ertelenir, silinmez.
- 🧱 **Özdeş TNT birleştirme:** Konumu, hızı ve fitili aynı olan TNT'ler tek entity olur (birebir sonuç).
- 📚 **Yığın patlama:** k özdeş patlama tek seferde hesaplanır; k ayrı patlamayla aynı krateri verir (WAVEFRONT).
- 🌋 **Yoğun patlama gruplama (Paper):** Aynı tick'te çok patlama olunca yakın olanlar gruplanıp birlikte hesaplanır.
- 🤖 **Otomatik uyum:** TPS düşünce sertleşir, sunucu toparlanınca gevşer.
- ⏱️ **Zaman bütçesi:** Dev patlamalar birkaç tick'e yayılır, ana thread takılmaz.
- 🖥️ **Oyun içi ayarlar:** Paper'da `/tntopt` menüsü, Fabric'te **Mod Menu** ekranı.
- 🎮 **İstemci FPS desteği (Fabric):** Patlama partiküllerini ve çizilen TNT'yi sınırlar.
- 🧩 Fabric API **gerekmez**. Mod Menu isteğe bağlıdır.
- 🌍 **Çok dilli:** English, Türkçe, Deutsch, Español, Русский. Paper/Folia: `language` ayarı (veya `auto` = her oyuncunun istemci dili); modlar Minecraft dilini izler.

### 📦 İndirme

[Sürümler](../../releases) sayfasında iki ayrı sürüm bulunur:

| Sürüm | Dosya | Nereye |
|---|---|---|
| **Paper** | `TNTOptimizer-Paper-x.y.z.jar` | sunucunun `plugins/` klasörü |
| **Fabric** | `TNTOptimizer-Fabric-x.y.z.jar` | `mods/` klasörü (sunucu veya istemci) |

> Deneysel derlemeler (Paper/Fabric 1.21.x, Folia, NeoForge ve Forge 26.1.2) release'lere eklenebilir; henüz doğrulanmadı. Folia sürümü sadedir: GUI, gruplama, birleştirme ve uyum yok.

### 🔧 Kurulum

**Paper**
1. Jar'ı `plugins/` klasörüne at, sunucuyu başlat.
2. Oyunda `/tntopt` yaz, ayar menüsü açılır.

**Fabric**
1. Fabric Loader (0.18.4+) kur, jar'ı `mods/` klasörüne at.
2. İstemcide ayar ekranı için [Mod Menu](https://modrinth.com/mod/modmenu) kur.
3. Dedicated sunucuda `config/tntoptimizer.json` dosyasını düzenle.

> Paper sürümü yalnızca **Paper** için yazılmıştır. Spigot/Bukkit desteklenmez.

### 🧠 Nasıl çalışır?

| Algoritma | Açıklama |
|---|---|
| **AUTO** | Güç ≤ 5 ise WAVEFRONT, daha büyükse RAY_CACHE kullanır *(varsayılan)* |
| **WAVEFRONT** | Enerji bloktan bloğa yayılır, her blok bir kez okunur. Küçük patlamada en hızlısı; krater vanilla'ya benzer ama birebir aynı değildir |
| **RAY_CACHE** | Vanilla ile aynı ışın mantığı, tekrar eden okumalar atlanır. Krater **birebir vanilla** |
| **VANILLA** | Hiçbir şeye dokunmaz |

İç testte (düz arazi, güç 4) dünya okuması yaklaşık **10.000'den 610'a** düşmüştür. Gerçek sunucu sonuçları donanıma, haritaya ve TNT sayısına göre değişir; [spark](https://spark.lucko.me/) ile önce/sonra karşılaştırmanı öneririz.

**Sadece Paper:** blok kaldırma zaman bütçeli olup tick'lere yayılır, droplar birleştirilir, ses ve partikül sınırlanır, yoğun patlamalar gruplanır.
**Sadece Fabric:** vanilla patlama kodu çalışır, yalnızca "hangi bloklar etkilenecek" hesabı (ve özdeş TNT birleştirme) değişir. Hata olursa mod vanilla'ya döner.

### ⚙️ Ayarlar

#### Paper — `/tntopt`

| Komut | Açıklama |
|---|---|
| `/tntopt` | Ayar menüsünü açar |
| `/tntopt reload` | `config.yml` dosyasını yeniden yükler |
| `/tntopt stats` | İstatistikleri gösterir |
| `/tntopt debug` | Teşhis: tick süreleri, kuyruklar, TPS |
| `/tntopt preset <name>` | Ön ayar uygular: `vanilla`, `balanced`, `performance`, `lowend` |
| `/tntopt bench [power] [runs]` (console: `bench <world> <x> <y> <z> [power] [runs]`) | Bulunduğun yerde (dünyayı değiştirmeden) kıyaslama: vanilla tarzı ve bizim algoritmalar (süre, okuma, krater) |
| `/tntopt lang <code>` | Dili ayarlar (auto/en/tr/de/es/ru) |

Yetki: `tntoptimizer.admin` (varsayılan: op)

| Ayar | Varsayılan | Açıklama |
|---|---|---|
| `enabled` | `true` | Genel açma/kapama |
| `tnt-only` | `true` | Sadece TNT ve TNT'li vagon |
| `engine` | `true` | Hızlı motor. Kapalıysa vanilla çalışır |
| `algorithm` | `AUTO` | AUTO / WAVEFRONT / RAY_CACHE / VANILLA |
| `auto-wavefront-max-power` | `5.0` | AUTO'da WAVEFRONT sınırı |
| `blocks-per-tick` | `20000` | Tick başına kaldırılan blok sayısı |
| `drop-percent` | `100` | Drop oranı (%) |
| `merge-drops` | `true` | Droplar tek yığında düşer |
| `explosions-per-tick` | `0` | Tick başına patlama bütçesi (0 = sınırsız). Fazlası ertelenir |
| `effects-per-tick` | `6` | Tick başına ses/partikül sayısı |
| `adaptive` | `true` | TPS düşünce gruplamayı ve bütçeleri sertleştirir |
| `dense-grouping` | `true` | Bir tick'te çok patlama olunca yakın olanları gruplar |
| `dense-threshold` | `12` | Gruplamanın başladığı patlama sayısı (tick başına) |
| `group-cell` | `1.5` | Gruplama hücresi (blok). Büyük = daha sert |
| `merge-tnt` | `true` | Özdeş TNT'leri tek entity'de birleştirir |
| `merge-min` | `24` | Bu kadar TNT takip edilince taramaya başlar |
| `tick-time-budget-ms` | `12` | Eklentinin tick başına en fazla harcayacağı süre (ms) |
| `max-velocity` | `10.0` | Patlamanın bir entity'ye verebileceği en yüksek hız (0 = kapalı) |
| `metrics-plugin-id` | `0` | bStats eklenti kimliği (0 = kapalı, hiçbir şey gönderilmez). Yalnızca bStats'lı derlemede etkindir; sunucu sahibi plugins/bStats/config.yml ile kapatabilir |
| `language` | `auto` | `auto` (her oyuncunun istemci dili), `en`, `tr`, `de`, `es` veya `ru` |

#### Fabric — Mod Menu veya `config/tntoptimizer.json`

Algoritma, kapsam (sadece TNT / tüm patlamalar), AUTO sınırı, direnç çarpanı, adaptif ışın, otomatik uyum, özdeş TNT birleştirme, istemci partikül sınırı ve mesafesi, TNT çizim sınırı, bütçesi ve mesafesi.

### ⚠️ Bilinen farklar

- **WAVEFRONT** krateri vanilla'dan biraz farklıdır; sert bloklarda (taş gibi) daha küçük çıkabilir. Birebir vanilla için `RAY_CACHE` seç.
- **Paper'da** hasar ve itme vanilla formülünün yaklaşığıdır (zırh/büyü etkisi yok). TNT topu yapılarını önce kendi sunucunda dene.
- **Fabric'te** blok kaldırma vanilla koduyla yapılır; çok büyük patlamalarda bu kısım hızlandırılmamıştır.
- **Gruplama (Paper)** yoğun patlamaları sonraki tick'in başında hesaplar; eşiğin altında vanilla yolu aynen çalışır.
- **Fabric'te birleştirme**, birleşen TNT başına en fazla 128 patlama uygular (ve tick başına yaklaşık 30 ms).
- **Oyun kuralları (Paper):** motor blok düşürme kuralını (`doTileDrops`/`blockDrops`) ve `tntExplosionDropDecay`'i dikkate alır (`respect-gamerules: true`); yansımayla okunur, API farklıysa vanilla varsayılanına döner.
- **Entegrasyonlar (deneysel):** geliştirici API'si (`ServicesManager` ile `TntOptimizerApi`), PlaceholderAPI yer tutucuları (`%tntopt_scale%`, `_tps`, `_fast`, …) ve WorldGuard bayrağı `tnt-optimizer` içeren isteğe bağlı ek eklenti jar'ı; bkz. `docs/API.md`.
- Patlama kodunu değiştiren diğer eklenti/modlarla uyumsuzluk olabilir.

### ❓ Sık sorulanlar

**Patlamalar iptal ediliyor mu?** Hayır. Paper'daki bütçe ayarı fazla patlamayı silmez, sonraki tick'e erteler.

**Krater vanilla'dan farklı, ne yapmalıyım?** `algorithm` değerini `RAY_CACHE` yap.

**İstemciye de kurmam gerekir mi?** Fabric sunucu için hayır. Partikül sınırı ve ayar ekranı için istemciye kurabilirsin.

### 🛠️ Derleme

JDK 25 ve Gradle gerekir.

```bash
gradle :paper:build     # paper/build/libs/
gradle :fabric:build    # fabric/build/libs/
```

```
common/   ortak hızlı patlama çekirdeği (Minecraft'tan bağımsız)
paper/    Paper eklentisi
fabric/   Fabric modu + Mod Menu ekranı
```

GitHub Actions, `main` dalına her yüklemede **Paper** ve **Fabric** için ayrı release oluşturur.

### 🐞 Sorun bildirme

[Issues](../../issues) sayfasında Minecraft/Paper/Fabric sürümünü, hata logunu ve ayarlarını paylaş.

### 📄 Lisans

MIT

[⬆ Başa dön](#top)

---
<a id="de"></a>

## Deutsch

**Schnelle Explosions-Engine für riesige TNT-Explosionen — Paper-Plugin & Fabric-Mod**

### ✨ Funktionen

- ⚡ **Schnelle Explosionsberechnung:** ersetzt die 1352-Strahlen-Berechnung von Vanilla durch Algorithmen, die deutlich weniger Blöcke lesen.
- 💣 **Keine Explosion wird abgebrochen:** Jedes TNT explodiert. Optional (Paper) wird Überlast verschoben, nie gelöscht.
- 🧱 **Zusammenführen identischer TNT:** TNT mit gleicher Position, Geschwindigkeit und Zündschnur wird zu einer Entity (exaktes Ergebnis).
- 📚 **Gestapelte Explosionen:** k identische Explosionen werden in einem Durchgang berechnet, mit demselben Krater wie k einzelne (WAVEFRONT).
- 🌋 **Gruppierung dichter Explosionen (Paper):** Passieren viele Explosionen in einem Tick, werden nahe zusammengefasst und gemeinsam berechnet.
- 🤖 **Adaptiv:** wird strenger, wenn die TPS fallen, und lockert sich bei Erholung.
- ⏱️ **Zeitbudget:** Riesige Explosionen werden auf mehrere Ticks verteilt, der Haupt-Thread hängt nicht.
- 🖥️ **Einstellungen im Spiel:** `/tntopt`-Menü auf Paper, **Mod Menu**-Bildschirm auf Fabric.
- 🎮 **Client-FPS-Hilfe (Fabric):** begrenzt Explosionspartikel und gerendertes TNT.
- 🧩 Fabric API wird **nicht benötigt**. Mod Menu ist optional.
- 🌍 **Mehrsprachig:** English, Türkçe, Deutsch, Español, Русский. Paper/Folia: Einstellung `language` (oder `auto` = Client-Sprache jedes Spielers); die Mods folgen der Minecraft-Sprache.

### 📦 Download

Auf der [Releases](../../releases)-Seite gibt es zwei getrennte Versionen:

| Edition | Datei | Ablegen in |
|---|---|---|
| **Paper** | `TNTOptimizer-Paper-x.y.z.jar` | Ordner `plugins/` des Servers |
| **Fabric** | `TNTOptimizer-Fabric-x.y.z.jar` | Ordner `mods/` (Server oder Client) |

> Experimentelle Builds (Paper/Fabric 1.21.x, Folia, NeoForge und Forge 26.1.2) können den Releases beigefügt sein; sie sind noch nicht verifiziert. Folia ist ein reduzierter Build: keine GUI, Gruppierung, Zusammenführung oder Anpassung.

### 🔧 Installation

**Paper**
1. Die Jar in `plugins/` legen und den Server starten.
2. Im Spiel `/tntopt` eingeben, das Einstellungsmenü öffnet sich.

**Fabric**
1. Fabric Loader (0.18.4+) installieren und die Jar in `mods/` legen.
2. Auf dem Client [Mod Menu](https://modrinth.com/mod/modmenu) für den Einstellungsbildschirm installieren.
3. Auf einem Dedicated Server `config/tntoptimizer.json` bearbeiten.

> Die Paper-Version ist nur für **Paper** geschrieben. Spigot/Bukkit wird nicht unterstützt.

### 🧠 Funktionsweise

| Algorithmus | Beschreibung |
|---|---|
| **AUTO** | Nutzt WAVEFRONT bei Stärke ≤ 5, RAY_CACHE bei größeren Explosionen *(Standard)* |
| **WAVEFRONT** | Energie breitet sich Block für Block aus, jeder Block wird nur einmal gelesen. Am schnellsten bei kleinen Explosionen; der Krater ähnelt Vanilla, ist aber nicht identisch |
| **RAY_CACHE** | Gleiche Strahlenlogik wie Vanilla, wiederholte Lesezugriffe entfallen. Der Krater ist **identisch mit Vanilla** |
| **VANILLA** | Ändert nichts |

In einem internen Test (flaches Gelände, Stärke 4) sanken die Weltzugriffe von etwa **10.000 auf 610**. Reale Serverwerte hängen von Hardware, Karte und TNT-Anzahl ab — wir empfehlen einen Vorher/Nachher-Vergleich mit [spark](https://spark.lucko.me/).

**Nur Paper:** Blockentfernung mit Zeitbudget auf Ticks verteilt, Drops zusammengefasst, Sounds und Partikel begrenzt, dichte Explosionen gruppiert.
**Nur Fabric:** Der Vanilla-Explosionscode läuft weiter; nur die Berechnung „welche Blöcke betroffen sind“ (und das Zusammenführen identischer TNT) wird ersetzt. Bei Fehlern fällt die Mod auf Vanilla zurück.

### ⚙️ Einstellungen

#### Paper — `/tntopt`

| Befehl | Beschreibung |
|---|---|
| `/tntopt` | Öffnet das Einstellungsmenü |
| `/tntopt reload` | Lädt `config.yml` neu |
| `/tntopt stats` | Zeigt Statistiken |
| `/tntopt debug` | Diagnose: Tick-Zeiten, Warteschlangen, TPS |
| `/tntopt preset <name>` | Wendet ein Preset an: `vanilla`, `balanced`, `performance`, `lowend` |
| `/tntopt bench [power] [runs]` (console: `bench <world> <x> <y> <z> [power] [runs]`) | Schreibgeschützter Benchmark an deiner Position: Vanilla-Stil vs. unsere Algorithmen (Zeit, Lesezugriffe, Krater) |
| `/tntopt lang <code>` | Stellt die Sprache ein (auto/en/tr/de/es/ru) |

Berechtigung: `tntoptimizer.admin` (Standard: OP)

| Einstellung | Standard | Beschreibung |
|---|---|---|
| `enabled` | `true` | Hauptschalter |
| `tnt-only` | `true` | Nur TNT und TNT-Loren |
| `engine` | `true` | Schnelle Engine. Bei „aus“ läuft Vanilla |
| `algorithm` | `AUTO` | AUTO / WAVEFRONT / RAY_CACHE / VANILLA |
| `auto-wavefront-max-power` | `5.0` | WAVEFRONT-Grenze bei AUTO |
| `blocks-per-tick` | `20000` | Pro Tick entfernte Blöcke |
| `drop-percent` | `100` | Drop-Rate (%) |
| `merge-drops` | `true` | Drops fallen als ein Stapel |
| `explosions-per-tick` | `0` | Explosionsbudget pro Tick (0 = unbegrenzt). Überschuss wird verschoben |
| `effects-per-tick` | `6` | Sounds/Partikel pro Tick |
| `adaptive` | `true` | Verschärft Gruppierung und Budgets, wenn die TPS fallen |
| `dense-grouping` | `true` | Fasst nahe Explosionen zusammen, wenn zu viele in einem Tick passieren |
| `dense-threshold` | `12` | Explosionen pro Tick, ab denen gruppiert wird |
| `group-cell` | `1.5` | Gruppierungszelle in Blöcken (größer = strenger) |
| `merge-tnt` | `true` | Führt identische TNT zu einer Entity zusammen |
| `merge-min` | `24` | Scan beginnt, wenn so viele TNT verfolgt werden |
| `tick-time-budget-ms` | `12` | Maximale Zeit des Plugins pro Tick (ms) |
| `max-velocity` | `10.0` | Maximale Geschwindigkeit, die eine Explosion einer Entity gibt (0 = aus) |
| `metrics-plugin-id` | `0` | bStats-Plugin-ID (0 = aus, es wird nichts gesendet). Nur im bStats-Build wirksam; Admins können es über plugins/bStats/config.yml abschalten |
| `language` | `auto` | `auto` (Client-Sprache jedes Spielers), `en`, `tr`, `de`, `es` oder `ru` |

#### Fabric — Mod Menu oder `config/tntoptimizer.json`

Algorithmus, Umfang (nur TNT / alle Explosionen), AUTO-Grenze, Widerstandsfaktor, adaptive Strahlen, automatische Anpassung, Zusammenführen identischer TNT, Client-Partikelgrenze und -distanz sowie TNT-Render-Grenze, -Budget und -Distanz.

### ⚠️ Bekannte Unterschiede

- **WAVEFRONT**-Krater weichen leicht von Vanilla ab und können in harten Blöcken (z. B. Stein) kleiner ausfallen. Für identische Krater `RAY_CACHE` wählen.
- **Auf Paper** sind Schaden und Rückstoß eine Annäherung an die Vanilla-Formel (keine Rüstungs-/Verzauberungseffekte). TNT-Kanonen vorher auf dem eigenen Server testen.
- **Auf Fabric** nutzt die Blockentfernung weiter den Vanilla-Code; sehr große Explosionen werden dort nicht beschleunigt.
- **Gruppierung (Paper)** berechnet dichte Explosionen zu Beginn des nächsten Ticks; unterhalb der Schwelle läuft der Vanilla-Weg unverändert.
- **Zusammenführen auf Fabric** wendet pro zusammengeführtem TNT höchstens 128 Explosionen an (und etwa 30 ms pro Tick).
- **Spielregeln (Paper):** Die Engine beachtet die Block-Drop-Regel (`doTileDrops`/`blockDrops`) und `tntExplosionDropDecay` (`respect-gamerules: true`); per Reflexion gelesen, bei abweichender API gelten Vanilla-Standardwerte.
- **Integrationen (experimentell):** Entwickler-API (`TntOptimizerApi` über `ServicesManager`), optionales Zusatz-JAR mit PlaceholderAPI-Platzhaltern (`%tntopt_scale%`, `_tps`, `_fast`, …) und WorldGuard-Flag `tnt-optimizer`; siehe `docs/API.md`.
- Andere Plugins/Mods, die den Explosionscode ändern, können Konflikte verursachen.

### ❓ FAQ

**Werden Explosionen abgebrochen?** Nein. Die Budget-Einstellung auf Paper verschiebt überschüssige Explosionen auf den nächsten Tick, statt sie zu löschen.

**Der Krater unterscheidet sich von Vanilla. Was tun?** `algorithm` auf `RAY_CACHE` setzen.

**Muss ich es auch auf dem Client installieren?** Für einen Fabric-Server nicht. Für Partikelgrenze und Einstellungsbildschirm kann es auf dem Client installiert werden.

### 🛠️ Kompilieren

Benötigt JDK 25 und Gradle.

```bash
gradle :paper:build     # paper/build/libs/
gradle :fabric:build    # fabric/build/libs/
```

```
common/   gemeinsamer schneller Explosionskern (Minecraft-unabhängig)
paper/    Paper-Plugin
fabric/   Fabric-Mod + Mod-Menu-Bildschirm
```

GitHub Actions erstellt bei jedem Push auf `main` getrennte **Paper**- und **Fabric**-Releases.

### 🐞 Probleme melden

Eröffne ein [Issue](../../issues) mit Minecraft-/Paper-/Fabric-Version, Fehlerlog und deinen Einstellungen.

### 📄 Lizenz

MIT

[⬆ Nach oben](#top)

---
<a id="es"></a>

## Español

**Motor de explosiones rápido para grandes explosiones de TNT — plugin de Paper y mod de Fabric**

### ✨ Características

- ⚡ **Cálculo de explosiones rápido:** sustituye el cálculo de 1352 rayos de vanilla por algoritmos que leen muchos menos bloques.
- 💣 **Ninguna explosión se cancela:** todo el TNT explota. Opcionalmente (Paper) la sobrecarga se aplaza, nunca se elimina.
- 🧱 **Fusión de TNT idéntico:** el TNT con la misma posición, velocidad y mecha se convierte en una sola entidad (resultado exacto).
- 📚 **Explosiones apiladas:** k explosiones idénticas se calculan de una vez, con el mismo cráter que k explosiones por separado (WAVEFRONT).
- 🌋 **Agrupación de explosiones densas (Paper):** cuando hay muchas explosiones en un tick, las cercanas se agrupan y se calculan juntas.
- 🤖 **Adaptativo:** se endurece cuando bajan los TPS y se relaja al recuperarse el servidor.
- ⏱️ **Presupuesto de tiempo:** las explosiones enormes se reparten en varios ticks para que el hilo principal no se bloquee.
- 🖥️ **Ajustes dentro del juego:** menú `/tntopt` en Paper, pantalla de **Mod Menu** en Fabric.
- 🎮 **Ayuda para los FPS del cliente (Fabric):** limita las partículas de explosión y el TNT renderizado.
- 🧩 **No** requiere Fabric API. Mod Menu es opcional.
- 🌍 **Multilingüe:** English, Türkçe, Deutsch, Español, Русский. Paper/Folia: ajuste `language` (o `auto` = idioma del cliente de cada jugador); los mods siguen el idioma de Minecraft.

### 📦 Descarga

En la página de [Releases](../../releases) hay dos versiones separadas:

| Edición | Archivo | Dónde instalar |
|---|---|---|
| **Paper** | `TNTOptimizer-Paper-x.y.z.jar` | carpeta `plugins/` del servidor |
| **Fabric** | `TNTOptimizer-Fabric-x.y.z.jar` | carpeta `mods/` (servidor o cliente) |

> Las compilaciones experimentales (Paper/Fabric 1.21.x, Folia, NeoForge y Forge 26.1.2) pueden adjuntarse a los releases; aún no están verificadas. Folia es una versión reducida: sin GUI, agrupación, fusión ni adaptación.

### 🔧 Instalación

**Paper**
1. Pon el jar en `plugins/` e inicia el servidor.
2. En el juego escribe `/tntopt` para abrir el menú de ajustes.

**Fabric**
1. Instala Fabric Loader (0.18.4+) y pon el jar en `mods/`.
2. En el cliente instala [Mod Menu](https://modrinth.com/mod/modmenu) para la pantalla de ajustes.
3. En un servidor dedicado edita `config/tntoptimizer.json`.

> La versión de Paper está escrita solo para **Paper**. Spigot/Bukkit no son compatibles.

### 🧠 Cómo funciona

| Algoritmo | Descripción |
|---|---|
| **AUTO** | Usa WAVEFRONT con potencia ≤ 5 y RAY_CACHE en explosiones mayores *(por defecto)* |
| **WAVEFRONT** | La energía se propaga bloque a bloque y cada bloque se lee una sola vez. Lo más rápido en explosiones pequeñas; el cráter es parecido al de vanilla, pero no idéntico |
| **RAY_CACHE** | Misma lógica de rayos que vanilla, se omiten las lecturas repetidas. El cráter es **idéntico al de vanilla** |
| **VANILLA** | No cambia nada |

En una prueba interna (terreno plano, potencia 4) las lecturas del mundo bajaron de unas **10.000 a 610**. Los resultados reales dependen del hardware, el mapa y la cantidad de TNT; recomendamos comparar antes y después con [spark](https://spark.lucko.me/).

**Solo Paper:** la eliminación de bloques tiene presupuesto de tiempo y se reparte en ticks, los drops se combinan, se limitan sonidos y partículas y se agrupan las explosiones densas.
**Solo Fabric:** el código de explosión de vanilla sigue ejecutándose; solo se reemplaza el cálculo de «qué bloques se ven afectados» (y la fusión de TNT idéntico). Si hay un error, el mod vuelve a vanilla.

### ⚙️ Ajustes

#### Paper — `/tntopt`

| Comando | Descripción |
|---|---|
| `/tntopt` | Abre el menú de ajustes |
| `/tntopt reload` | Recarga `config.yml` |
| `/tntopt stats` | Muestra estadísticas |
| `/tntopt debug` | Diagnóstico: tiempos de tick, colas, TPS |
| `/tntopt preset <name>` | Aplica un preajuste: `vanilla`, `balanced`, `performance`, `lowend` |
| `/tntopt bench [power] [runs]` (console: `bench <world> <x> <y> <z> [power] [runs]`) | Benchmark de solo lectura en tu posición: estilo vanilla frente a nuestros algoritmos (tiempo, lecturas, cráter) |
| `/tntopt lang <code>` | Establece el idioma (auto/en/tr/de/es/ru) |

Permiso: `tntoptimizer.admin` (por defecto: op)

| Ajuste | Valor por defecto | Descripción |
|---|---|---|
| `enabled` | `true` | Interruptor general |
| `tnt-only` | `true` | Solo TNT y vagonetas con TNT |
| `engine` | `true` | Motor rápido. Si está apagado, funciona vanilla |
| `algorithm` | `AUTO` | AUTO / WAVEFRONT / RAY_CACHE / VANILLA |
| `auto-wavefront-max-power` | `5.0` | Límite de WAVEFRONT en AUTO |
| `blocks-per-tick` | `20000` | Bloques eliminados por tick |
| `drop-percent` | `100` | Tasa de drops (%) |
| `merge-drops` | `true` | Los drops caen en una sola pila |
| `explosions-per-tick` | `0` | Presupuesto de explosiones por tick (0 = ilimitado). El exceso se aplaza |
| `effects-per-tick` | `6` | Sonidos/partículas por tick |
| `adaptive` | `true` | Endurece la agrupación y los presupuestos cuando bajan los TPS |
| `dense-grouping` | `true` | Agrupa explosiones cercanas si hay demasiadas en un tick |
| `dense-threshold` | `12` | Explosiones por tick a partir de las cuales se agrupa |
| `group-cell` | `1.5` | Tamaño de la celda de agrupación en bloques (mayor = más estricto) |
| `merge-tnt` | `true` | Fusiona TNT idéntico en una sola entidad |
| `merge-min` | `24` | Empieza a escanear cuando se siguen tantos TNT |
| `tick-time-budget-ms` | `12` | Tiempo máximo que el plugin puede usar por tick (ms) |
| `max-velocity` | `10.0` | Velocidad máxima que una explosión puede dar a una entidad (0 = desactivado) |
| `metrics-plugin-id` | `0` | ID del plugin en bStats (0 = desactivado, no se envía nada). Solo funciona en la compilación con bStats; los admins pueden desactivarlo en plugins/bStats/config.yml |
| `language` | `auto` | `auto` (idioma del cliente de cada jugador), `en`, `tr`, `de`, `es` o `ru` |

#### Fabric — Mod Menu o `config/tntoptimizer.json`

Algoritmo, alcance (solo TNT / todas las explosiones), límite de AUTO, factor de resistencia, rayos adaptativos, adaptación automática, fusión de TNT idéntico, límite y distancia de partículas del cliente, y límite, presupuesto y distancia de renderizado de TNT.

### ⚠️ Diferencias conocidas

- Los cráteres de **WAVEFRONT** difieren un poco de vanilla y pueden ser menores en bloques duros (p. ej. piedra). Elige `RAY_CACHE` para cráteres idénticos.
- **En Paper**, el daño y el retroceso aproximan la fórmula de vanilla (sin efectos de armadura/encantamientos). Prueba primero los cañones de TNT en tu servidor.
- **En Fabric**, la eliminación de bloques sigue usando el código de vanilla, así que las explosiones muy grandes no se aceleran ahí.
- **La agrupación (Paper)** calcula las explosiones densas al inicio del siguiente tick; por debajo del umbral el camino de vanilla se ejecuta sin cambios.
- **La fusión en Fabric** aplica como máximo 128 explosiones por TNT fusionado (y unos 30 ms por tick).
- **Reglas de juego (Paper):** el motor respeta la regla de drops de bloques (`doTileDrops`/`blockDrops`) y `tntExplosionDropDecay` (`respect-gamerules: true`); se leen por reflexión y, si la API difiere, se usan los valores vanilla.
- **Integraciones (experimental):** API para desarrolladores (`TntOptimizerApi` vía `ServicesManager`), jar adicional opcional con marcadores de PlaceholderAPI (`%tntopt_scale%`, `_tps`, `_fast`, …) y bandera de WorldGuard `tnt-optimizer`; ver `docs/API.md`.
- Otros plugins/mods que cambien el código de explosiones pueden entrar en conflicto.

### ❓ Preguntas frecuentes

**¿Se cancelan las explosiones?** No. El ajuste de presupuesto de Paper aplaza las explosiones sobrantes al siguiente tick en lugar de eliminarlas.

**El cráter es distinto al de vanilla. ¿Qué hago?** Pon `algorithm` en `RAY_CACHE`.

**¿Debo instalarlo también en el cliente?** No para un servidor Fabric. Puedes instalarlo en el cliente para el límite de partículas y la pantalla de ajustes.

### 🛠️ Compilación

Requiere JDK 25 y Gradle.

```bash
gradle :paper:build     # paper/build/libs/
gradle :fabric:build    # fabric/build/libs/
```

```
common/   núcleo rápido de explosiones compartido (independiente de Minecraft)
paper/    plugin de Paper
fabric/   mod de Fabric + pantalla de Mod Menu
```

GitHub Actions crea releases separados de **Paper** y **Fabric** en cada push a `main`.

### 🐞 Reportar problemas

Abre un [issue](../../issues) con tu versión de Minecraft/Paper/Fabric, el registro de errores y tus ajustes.

### 📄 Licencia

MIT

[⬆ Volver arriba](#top)

---
<a id="ru"></a>

## Русский

**Быстрый движок взрывов для огромных взрывов TNT — плагин для Paper и мод для Fabric**

### ✨ Возможности

- ⚡ **Быстрый расчёт взрывов:** вместо расчёта по 1352 лучам из ванили используются алгоритмы, читающие гораздо меньше блоков.
- 💣 **Ни один взрыв не отменяется:** весь TNT взрывается. По желанию (Paper) перегрузка откладывается, но не удаляется.
- 🧱 **Объединение одинаковых TNT:** TNT с одинаковой позицией, скоростью и запалом становится одной сущностью (точный результат).
- 📚 **Стопка взрывов:** k одинаковых взрывов считаются за один проход и дают тот же кратер, что k отдельных (WAVEFRONT).
- 🌋 **Группировка плотных взрывов (Paper):** если за тик происходит много взрывов, близкие объединяются и считаются вместе.
- 🤖 **Адаптивность:** ужесточается при падении TPS и ослабляется после восстановления сервера.
- ⏱️ **Бюджет времени:** огромные взрывы распределяются на несколько тиков, главный поток не зависает.
- 🖥️ **Настройки в игре:** меню `/tntopt` на Paper, экран **Mod Menu** на Fabric.
- 🎮 **Помощь клиентскому FPS (Fabric):** ограничивает частицы взрывов и отрисовку TNT.
- 🧩 Fabric API **не требуется**. Mod Menu необязателен.
- 🌍 **Многоязычность:** English, Türkçe, Deutsch, Español, Русский. Paper/Folia: параметр `language` (или `auto` = язык клиента каждого игрока); моды следуют языку Minecraft.

### 📦 Скачать

На странице [Релизов](../../releases) доступны две отдельные версии:

| Версия | Файл | Куда класть |
|---|---|---|
| **Paper** | `TNTOptimizer-Paper-x.y.z.jar` | папка `plugins/` сервера |
| **Fabric** | `TNTOptimizer-Fabric-x.y.z.jar` | папка `mods/` (сервер или клиент) |

> Экспериментальные сборки (Paper/Fabric 1.21.x, Folia, NeoForge и Forge 26.1.2) могут прилагаться к релизам; они пока не проверены. Folia — урезанная сборка: без GUI, группировки, объединения и адаптации.

### 🔧 Установка

**Paper**
1. Положите jar в `plugins/` и запустите сервер.
2. В игре введите `/tntopt`, откроется меню настроек.

**Fabric**
1. Установите Fabric Loader (0.18.4+) и положите jar в `mods/`.
2. На клиенте установите [Mod Menu](https://modrinth.com/mod/modmenu) для экрана настроек.
3. На выделенном сервере правьте `config/tntoptimizer.json`.

> Версия для Paper написана только для **Paper**. Spigot/Bukkit не поддерживаются.

### 🧠 Как это работает

| Алгоритм | Описание |
|---|---|
| **AUTO** | WAVEFRONT при мощности ≤ 5, RAY_CACHE для более крупных взрывов *(по умолчанию)* |
| **WAVEFRONT** | Энергия распространяется от блока к блоку, каждый блок читается один раз. Быстрее всего на малых взрывах; кратер похож на ванильный, но не идентичен |
| **RAY_CACHE** | Та же логика лучей, что в ванили, повторные чтения пропускаются. Кратер **идентичен ванильному** |
| **VANILLA** | Ничего не меняет |

Во внутреннем тесте (плоская местность, мощность 4) число чтений мира снизилось примерно с **10 000 до 610**. Реальные результаты зависят от железа, карты и количества TNT — рекомендуем сравнить «до/после» с помощью [spark](https://spark.lucko.me/).

**Только Paper:** удаление блоков идёт с бюджетом времени и распределяется по тикам, дропы объединяются, звуки и частицы ограничиваются, плотные взрывы группируются.
**Только Fabric:** ванильный код взрыва продолжает работать; заменяется только расчёт «какие блоки затронуты» (и объединение одинаковых TNT). При ошибке мод возвращается к ванили.

### ⚙️ Настройки

#### Paper — `/tntopt`

| Команда | Описание |
|---|---|
| `/tntopt` | Открывает меню настроек |
| `/tntopt reload` | Перезагружает `config.yml` |
| `/tntopt stats` | Показывает статистику |
| `/tntopt debug` | Диагностика: время тиков, очереди, TPS |
| `/tntopt preset <name>` | Применяет пресет: `vanilla`, `balanced`, `performance`, `lowend` |
| `/tntopt bench [power] [runs]` (console: `bench <world> <x> <y> <z> [power] [runs]`) | Тест только для чтения на вашей позиции: ванильный стиль против наших алгоритмов (время, чтения, кратер) |
| `/tntopt lang <code>` | Устанавливает язык (auto/en/tr/de/es/ru) |

Право: `tntoptimizer.admin` (по умолчанию: оператор)

| Параметр | По умолчанию | Описание |
|---|---|---|
| `enabled` | `true` | Главный переключатель |
| `tnt-only` | `true` | Только TNT и вагонетки с TNT |
| `engine` | `true` | Быстрый движок. При выключении работает ваниль |
| `algorithm` | `AUTO` | AUTO / WAVEFRONT / RAY_CACHE / VANILLA |
| `auto-wavefront-max-power` | `5.0` | Предел WAVEFRONT в режиме AUTO |
| `blocks-per-tick` | `20000` | Блоков удаляется за тик |
| `drop-percent` | `100` | Доля дропа (%) |
| `merge-drops` | `true` | Дропы падают одной стопкой |
| `explosions-per-tick` | `0` | Бюджет взрывов за тик (0 = без ограничений). Излишек откладывается |
| `effects-per-tick` | `6` | Звуков/частиц за тик |
| `adaptive` | `true` | Ужесточает группировку и бюджеты при падении TPS |
| `dense-grouping` | `true` | Группирует близкие взрывы, если их за тик слишком много |
| `dense-threshold` | `12` | Число взрывов за тик, с которого начинается группировка |
| `group-cell` | `1.5` | Размер ячейки группировки в блоках (больше = строже) |
| `merge-tnt` | `true` | Объединяет одинаковые TNT в одну сущность |
| `merge-min` | `24` | Сканирование начинается, когда отслеживается столько TNT |
| `tick-time-budget-ms` | `12` | Максимальное время плагина за тик (мс) |
| `max-velocity` | `10.0` | Максимальная скорость, которую взрыв может придать сущности (0 = выкл.) |
| `metrics-plugin-id` | `0` | ID плагина bStats (0 = выкл., ничего не отправляется). Работает только в сборке с bStats; админ может отключить в plugins/bStats/config.yml |
| `language` | `auto` | `auto` (язык клиента каждого игрока), `en`, `tr`, `de`, `es` или `ru` |

#### Fabric — Mod Menu или `config/tntoptimizer.json`

Алгоритм, область действия (только TNT / все взрывы), предел AUTO, коэффициент сопротивления, адаптивные лучи, автоматическая адаптация, объединение одинаковых TNT, лимит и дистанция частиц на клиенте, лимит, бюджет и дистанция отрисовки TNT.

### ⚠️ Известные отличия

- Кратеры **WAVEFRONT** немного отличаются от ванильных и могут быть меньше в твёрдых блоках (например, камень). Для идентичных кратеров выберите `RAY_CACHE`.
- **На Paper** урон и отбрасывание приближены к ванильной формуле (без учёта брони и чар). Сначала проверьте TNT-пушки на своём сервере.
- **На Fabric** удаление блоков по-прежнему выполняется ванильным кодом, поэтому очень крупные взрывы там не ускоряются.
- **Группировка (Paper)** считает плотные взрывы в начале следующего тика; ниже порога ванильный путь работает без изменений.
- **Объединение на Fabric** применяет не более 128 взрывов на объединённый TNT (и около 30 мс за тик).
- **Игровые правила (Paper):** движок учитывает правило выпадения блоков (`doTileDrops`/`blockDrops`) и `tntExplosionDropDecay` (`respect-gamerules: true`); читаются через рефлексию, при другом API — значения по умолчанию как в vanilla.
- **Интеграции (экспериментально):** API для разработчиков (`TntOptimizerApi` через `ServicesManager`), необязательный дополнительный jar с плейсхолдерами PlaceholderAPI (`%tntopt_scale%`, `_tps`, `_fast`, …) и флагом WorldGuard `tnt-optimizer`; см. `docs/API.md`.
- Другие плагины/моды, меняющие код взрывов, могут конфликтовать.

### ❓ Частые вопросы

**Отменяются ли взрывы?** Нет. Настройка бюджета на Paper откладывает лишние взрывы на следующий тик, а не удаляет их.

**Кратер отличается от ванильного. Что делать?** Установите `algorithm` в `RAY_CACHE`.

**Нужно ли ставить и на клиент?** Для Fabric-сервера нет. На клиент можно поставить ради лимита частиц и экрана настроек.

### 🛠️ Сборка

Нужны JDK 25 и Gradle.

```bash
gradle :paper:build     # paper/build/libs/
gradle :fabric:build    # fabric/build/libs/
```

```
common/   общее быстрое ядро взрывов (не зависит от Minecraft)
paper/    плагин для Paper
fabric/   мод Fabric + экран Mod Menu
```

GitHub Actions при каждом push в `main` создаёт отдельные релизы **Paper** и **Fabric**.

### 🐞 Сообщить о проблеме

Создайте [issue](../../issues), указав версию Minecraft/Paper/Fabric, лог ошибки и ваши настройки.

### 📄 Лицензия

MIT

[⬆ Наверх](#top)
