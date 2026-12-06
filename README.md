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
- 🌋 **Built for huge blasts:** ray count scales with power on large explosions; on Paper, block removal is spread over a few ticks so the server doesn't freeze.
- 🖥️ **In-game settings:** `/tntopt` GUI on Paper, **Mod Menu** screen on Fabric.
- 🎮 **Client FPS help (Fabric):** limits explosion particles when many blasts happen.
- 🔗 **Chain TNT** keeps working: TNT blocks destroyed by a blast get primed.
- 🧩 Fabric API is **not required**. Mod Menu is optional.

### 📦 Download

Two separate builds are published on the [Releases](../../releases) page:

| Edition | File | Install into |
|---|---|---|
| **Paper** | `TNTOptimizer-Paper-x.y.z.jar` | server `plugins/` folder |
| **Fabric** | `TNTOptimizer-Fabric-x.y.z.jar` | `mods/` folder (server or client) |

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

**Paper only:** block removal is spread over ticks, drops are merged, sounds and particles are limited.
**Fabric only:** vanilla explosion code still runs; only "which blocks are affected" is replaced. On any error the mod falls back to vanilla.

### ⚙️ Settings

#### Paper — `/tntopt`

| Command | Description |
|---|---|
| `/tntopt` | Opens the settings menu |
| `/tntopt reload` | Reloads `config.yml` |
| `/tntopt stats` | Shows statistics |

Permission: `tntoptimizer.admin` (default: op)

| Setting | Default | Description |
|---|---|---|
| `enabled` | `true` | Master switch |
| `tnt-only` | `true` | TNT and TNT minecarts only |
| `engine` | `true` | Fast engine. Vanilla runs when off |
| `algorithm` | `AUTO` | AUTO / WAVEFRONT / RAY_CACHE / VANILLA |
| `auto-wavefront-max-power` | `5.0` | WAVEFRONT limit used by AUTO |
| `blocks-per-tick` | `40000` | Blocks removed per tick |
| `drop-percent` | `100` | Drop rate (%) |
| `merge-drops` | `true` | Drops fall as one stack |
| `explosions-per-tick` | `0` | Explosion budget per tick (0 = unlimited). Excess is deferred |
| `effects-per-tick` | `6` | Sounds/particles per tick |

#### Fabric — Mod Menu or `config/tntoptimizer.json`

Algorithm, scope (TNT only / all explosions), AUTO limit, resistance factor, adaptive rays and the client particle limit.

### ⚠️ Known differences

- **WAVEFRONT** craters differ slightly from vanilla and can be smaller in hard blocks (e.g. stone). Pick `RAY_CACHE` for vanilla-identical craters.
- **On Paper**, damage and knockback approximate vanilla's formula (no armor/enchantment effects). Test TNT-cannon builds on your server first.
- **On Fabric**, block removal still uses vanilla code, so very large blasts are not accelerated there.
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
- 🌋 **Dev patlamalara uygun:** Büyük patlamalarda ışın sayısı güce göre artar. Paper'da blok kaldırma birkaç tick'e yayılır, sunucu donmaz.
- 🖥️ **Oyun içi ayarlar:** Paper'da `/tntopt` menüsü, Fabric'te **Mod Menu** ekranı.
- 🎮 **İstemci FPS desteği (Fabric):** Çok sayıda patlamada patlama partiküllerini sınırlar.
- 🔗 **Zincirleme TNT** korunur: Patlamada kırılan TNT blokları ateşlenir.
- 🧩 Fabric API **gerekmez**. Mod Menu isteğe bağlıdır.

### 📦 İndirme

[Sürümler](../../releases) sayfasında iki ayrı sürüm bulunur:

| Sürüm | Dosya | Nereye |
|---|---|---|
| **Paper** | `TNTOptimizer-Paper-x.y.z.jar` | sunucunun `plugins/` klasörü |
| **Fabric** | `TNTOptimizer-Fabric-x.y.z.jar` | `mods/` klasörü (sunucu veya istemci) |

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

**Sadece Paper:** blok kaldırma tick'lere yayılır, droplar birleştirilir, ses ve partikül sınırlanır.
**Sadece Fabric:** vanilla patlama kodu çalışır, yalnızca "hangi bloklar etkilenecek" hesabı değişir. Hata olursa mod vanilla'ya döner.

### ⚙️ Ayarlar

#### Paper — `/tntopt`

| Komut | Açıklama |
|---|---|
| `/tntopt` | Ayar menüsünü açar |
| `/tntopt reload` | `config.yml` dosyasını yeniden yükler |
| `/tntopt stats` | İstatistikleri gösterir |

Yetki: `tntoptimizer.admin` (varsayılan: op)

| Ayar | Varsayılan | Açıklama |
|---|---|---|
| `enabled` | `true` | Genel açma/kapama |
| `tnt-only` | `true` | Sadece TNT ve TNT'li vagon |
| `engine` | `true` | Hızlı motor. Kapalıysa vanilla çalışır |
| `algorithm` | `AUTO` | AUTO / WAVEFRONT / RAY_CACHE / VANILLA |
| `auto-wavefront-max-power` | `5.0` | AUTO'da WAVEFRONT sınırı |
| `blocks-per-tick` | `40000` | Tick başına kaldırılan blok sayısı |
| `drop-percent` | `100` | Drop oranı (%) |
| `merge-drops` | `true` | Droplar tek yığında düşer |
| `explosions-per-tick` | `0` | Tick başına patlama bütçesi (0 = sınırsız). Fazlası ertelenir |
| `effects-per-tick` | `6` | Tick başına ses/partikül sayısı |

#### Fabric — Mod Menu veya `config/tntoptimizer.json`

Algoritma, kapsam (sadece TNT / tüm patlamalar), AUTO sınırı, direnç çarpanı, adaptif ışın ve istemci partikül sınırı.

### ⚠️ Bilinen farklar

- **WAVEFRONT** krateri vanilla'dan biraz farklıdır; sert bloklarda (taş gibi) daha küçük çıkabilir. Birebir vanilla için `RAY_CACHE` seç.
- **Paper'da** hasar ve itme vanilla formülünün yaklaşığıdır (zırh/büyü etkisi yok). TNT topu yapılarını önce kendi sunucunda dene.
- **Fabric'te** blok kaldırma vanilla koduyla yapılır; çok büyük patlamalarda bu kısım hızlandırılmamıştır.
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
- 🌋 **Für riesige Explosionen gebaut:** Die Strahlenzahl wächst mit der Stärke; auf Paper wird das Entfernen der Blöcke auf mehrere Ticks verteilt, der Server friert nicht ein.
- 🖥️ **Einstellungen im Spiel:** `/tntopt`-Menü auf Paper, **Mod Menu**-Bildschirm auf Fabric.
- 🎮 **Client-FPS-Hilfe (Fabric):** begrenzt Explosionspartikel bei vielen Explosionen.
- 🔗 **Ketten-TNT** funktioniert weiter: Von einer Explosion zerstörte TNT-Blöcke werden gezündet.
- 🧩 Fabric API wird **nicht benötigt**. Mod Menu ist optional.

### 📦 Download

Auf der [Releases](../../releases)-Seite gibt es zwei getrennte Versionen:

| Edition | Datei | Ablegen in |
|---|---|---|
| **Paper** | `TNTOptimizer-Paper-x.y.z.jar` | Ordner `plugins/` des Servers |
| **Fabric** | `TNTOptimizer-Fabric-x.y.z.jar` | Ordner `mods/` (Server oder Client) |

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

**Nur Paper:** Blockentfernung wird auf Ticks verteilt, Drops werden zusammengefasst, Sounds und Partikel begrenzt.
**Nur Fabric:** Der Vanilla-Explosionscode läuft weiter; nur die Berechnung „welche Blöcke betroffen sind“ wird ersetzt. Bei Fehlern fällt die Mod auf Vanilla zurück.

### ⚙️ Einstellungen

#### Paper — `/tntopt`

| Befehl | Beschreibung |
|---|---|
| `/tntopt` | Öffnet das Einstellungsmenü |
| `/tntopt reload` | Lädt `config.yml` neu |
| `/tntopt stats` | Zeigt Statistiken |

Berechtigung: `tntoptimizer.admin` (Standard: OP)

| Einstellung | Standard | Beschreibung |
|---|---|---|
| `enabled` | `true` | Hauptschalter |
| `tnt-only` | `true` | Nur TNT und TNT-Loren |
| `engine` | `true` | Schnelle Engine. Bei „aus“ läuft Vanilla |
| `algorithm` | `AUTO` | AUTO / WAVEFRONT / RAY_CACHE / VANILLA |
| `auto-wavefront-max-power` | `5.0` | WAVEFRONT-Grenze bei AUTO |
| `blocks-per-tick` | `40000` | Pro Tick entfernte Blöcke |
| `drop-percent` | `100` | Drop-Rate (%) |
| `merge-drops` | `true` | Drops fallen als ein Stapel |
| `explosions-per-tick` | `0` | Explosionsbudget pro Tick (0 = unbegrenzt). Überschuss wird verschoben |
| `effects-per-tick` | `6` | Sounds/Partikel pro Tick |

#### Fabric — Mod Menu oder `config/tntoptimizer.json`

Algorithmus, Umfang (nur TNT / alle Explosionen), AUTO-Grenze, Widerstandsfaktor, adaptive Strahlen und Client-Partikelgrenze.

### ⚠️ Bekannte Unterschiede

- **WAVEFRONT**-Krater weichen leicht von Vanilla ab und können in harten Blöcken (z. B. Stein) kleiner ausfallen. Für identische Krater `RAY_CACHE` wählen.
- **Auf Paper** sind Schaden und Rückstoß eine Annäherung an die Vanilla-Formel (keine Rüstungs-/Verzauberungseffekte). TNT-Kanonen vorher auf dem eigenen Server testen.
- **Auf Fabric** nutzt die Blockentfernung weiter den Vanilla-Code; sehr große Explosionen werden dort nicht beschleunigt.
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
- 🌋 **Pensado para explosiones enormes:** el número de rayos crece con la potencia; en Paper la eliminación de bloques se reparte en varios ticks y el servidor no se congela.
- 🖥️ **Ajustes dentro del juego:** menú `/tntopt` en Paper, pantalla de **Mod Menu** en Fabric.
- 🎮 **Ayuda para los FPS del cliente (Fabric):** limita las partículas de explosión cuando hay muchas.
- 🔗 **El TNT en cadena** sigue funcionando: los bloques de TNT destruidos por una explosión se encienden.
- 🧩 **No** requiere Fabric API. Mod Menu es opcional.

### 📦 Descarga

En la página de [Releases](../../releases) hay dos versiones separadas:

| Edición | Archivo | Dónde instalar |
|---|---|---|
| **Paper** | `TNTOptimizer-Paper-x.y.z.jar` | carpeta `plugins/` del servidor |
| **Fabric** | `TNTOptimizer-Fabric-x.y.z.jar` | carpeta `mods/` (servidor o cliente) |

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

**Solo Paper:** la eliminación de bloques se reparte en ticks, los drops se combinan y se limitan sonidos y partículas.
**Solo Fabric:** el código de explosión de vanilla sigue ejecutándose; solo se reemplaza el cálculo de «qué bloques se ven afectados». Si hay un error, el mod vuelve a vanilla.

### ⚙️ Ajustes

#### Paper — `/tntopt`

| Comando | Descripción |
|---|---|
| `/tntopt` | Abre el menú de ajustes |
| `/tntopt reload` | Recarga `config.yml` |
| `/tntopt stats` | Muestra estadísticas |

Permiso: `tntoptimizer.admin` (por defecto: op)

| Ajuste | Valor por defecto | Descripción |
|---|---|---|
| `enabled` | `true` | Interruptor general |
| `tnt-only` | `true` | Solo TNT y vagonetas con TNT |
| `engine` | `true` | Motor rápido. Si está apagado, funciona vanilla |
| `algorithm` | `AUTO` | AUTO / WAVEFRONT / RAY_CACHE / VANILLA |
| `auto-wavefront-max-power` | `5.0` | Límite de WAVEFRONT en AUTO |
| `blocks-per-tick` | `40000` | Bloques eliminados por tick |
| `drop-percent` | `100` | Tasa de drops (%) |
| `merge-drops` | `true` | Los drops caen en una sola pila |
| `explosions-per-tick` | `0` | Presupuesto de explosiones por tick (0 = ilimitado). El exceso se aplaza |
| `effects-per-tick` | `6` | Sonidos/partículas por tick |

#### Fabric — Mod Menu o `config/tntoptimizer.json`

Algoritmo, alcance (solo TNT / todas las explosiones), límite de AUTO, factor de resistencia, rayos adaptativos y límite de partículas del cliente.

### ⚠️ Diferencias conocidas

- Los cráteres de **WAVEFRONT** difieren un poco de vanilla y pueden ser menores en bloques duros (p. ej. piedra). Elige `RAY_CACHE` para cráteres idénticos.
- **En Paper**, el daño y el retroceso aproximan la fórmula de vanilla (sin efectos de armadura/encantamientos). Prueba primero los cañones de TNT en tu servidor.
- **En Fabric**, la eliminación de bloques sigue usando el código de vanilla, así que las explosiones muy grandes no se aceleran ahí.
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
- 🌋 **Рассчитано на огромные взрывы:** число лучей растёт вместе с мощностью; на Paper удаление блоков распределяется на несколько тиков, сервер не зависает.
- 🖥️ **Настройки в игре:** меню `/tntopt` на Paper, экран **Mod Menu** на Fabric.
- 🎮 **Помощь клиентскому FPS (Fabric):** ограничивает частицы взрывов при множестве взрывов.
- 🔗 **Цепной TNT** работает: блоки TNT, разрушенные взрывом, поджигаются.
- 🧩 Fabric API **не требуется**. Mod Menu необязателен.

### 📦 Скачать

На странице [Релизов](../../releases) доступны две отдельные версии:

| Версия | Файл | Куда класть |
|---|---|---|
| **Paper** | `TNTOptimizer-Paper-x.y.z.jar` | папка `plugins/` сервера |
| **Fabric** | `TNTOptimizer-Fabric-x.y.z.jar` | папка `mods/` (сервер или клиент) |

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

**Только Paper:** удаление блоков распределяется по тикам, дропы объединяются, звуки и частицы ограничиваются.
**Только Fabric:** ванильный код взрыва продолжает работать; заменяется только расчёт «какие блоки затронуты». При ошибке мод возвращается к ванили.

### ⚙️ Настройки

#### Paper — `/tntopt`

| Команда | Описание |
|---|---|
| `/tntopt` | Открывает меню настроек |
| `/tntopt reload` | Перезагружает `config.yml` |
| `/tntopt stats` | Показывает статистику |

Право: `tntoptimizer.admin` (по умолчанию: оператор)

| Параметр | По умолчанию | Описание |
|---|---|---|
| `enabled` | `true` | Главный переключатель |
| `tnt-only` | `true` | Только TNT и вагонетки с TNT |
| `engine` | `true` | Быстрый движок. При выключении работает ваниль |
| `algorithm` | `AUTO` | AUTO / WAVEFRONT / RAY_CACHE / VANILLA |
| `auto-wavefront-max-power` | `5.0` | Предел WAVEFRONT в режиме AUTO |
| `blocks-per-tick` | `40000` | Блоков удаляется за тик |
| `drop-percent` | `100` | Доля дропа (%) |
| `merge-drops` | `true` | Дропы падают одной стопкой |
| `explosions-per-tick` | `0` | Бюджет взрывов за тик (0 = без ограничений). Излишек откладывается |
| `effects-per-tick` | `6` | Звуков/частиц за тик |

#### Fabric — Mod Menu или `config/tntoptimizer.json`

Алгоритм, область действия (только TNT / все взрывы), предел AUTO, коэффициент сопротивления, адаптивные лучи и лимит частиц на клиенте.

### ⚠️ Известные отличия

- Кратеры **WAVEFRONT** немного отличаются от ванильных и могут быть меньше в твёрдых блоках (например, камень). Для идентичных кратеров выберите `RAY_CACHE`.
- **На Paper** урон и отбрасывание приближены к ванильной формуле (без учёта брони и чар). Сначала проверьте TNT-пушки на своём сервере.
- **На Fabric** удаление блоков по-прежнему выполняется ванильным кодом, поэтому очень крупные взрывы там не ускоряются.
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
