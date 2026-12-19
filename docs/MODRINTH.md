# Modrinth sayfa metni / Modrinth page text

Başlık / Title: **TNT Optimizer**
Kısa açıklama / Summary (≤ 256 karakter):
> Fast TNT explosion engine for huge blasts — merges identical TNT, groups dense explosions and adapts to server load. Paper plugin + Fabric mod. / Dev TNT patlamaları için hızlı patlama motoru.

Kategoriler / Categories: `optimization`, `technology`, `utility`
Yükleyiciler / Loaders: Paper (plugin), Fabric — Sürüm / Game version: 26.1.2
Ortam / Environment: Fabric → client + server (isteğe bağlı), Paper → server

---

## English

**TNT Optimizer** makes huge TNT explosions much cheaper to calculate — without cancelling a single explosion.

**What it does**
- **Fast explosion math:** replaces vanilla's 1352-ray calculation with algorithms that read far fewer blocks (`AUTO`, `WAVEFRONT`, `RAY_CACHE`).
- **Identical TNT merging:** TNT with the same position, velocity and fuse becomes one entity (exact result).
- **Stacked explosions:** k identical blasts are computed in one pass.
- **Dense explosion grouping (Paper):** when many blasts happen in one tick, nearby ones are grouped.
- **Adaptive:** gets stricter when TPS drops, relaxes when the server recovers.
- **Time-budgeted:** huge blasts are spread over a few ticks, so the main thread doesn't stall.
- **Client FPS (Fabric):** limits explosion particles and rendered TNT.
- **In-game settings:** `/tntopt` GUI (Paper) and Mod Menu screen (Fabric).

**Languages:** English, Türkçe, Deutsch, Español, Русский (Paper: `language` setting or per-player `auto`; mods follow the Minecraft language).

**Honest notes**
- `WAVEFRONT` craters are close to vanilla but not identical; choose `RAY_CACHE` for vanilla-identical craters.
- On Paper, damage/knockback approximate vanilla's formula.
- Fabric does not replace block removal or entity damage; very large blasts are not accelerated there.
- Please measure on your own server (see the benchmark guide) and share results.

**Install:** Paper → `plugins/`, Fabric → `mods/` (Mod Menu recommended).

---

## Türkçe

**TNT Optimizer**, tek bir patlamayı bile iptal etmeden dev TNT patlamalarının hesaplamasını çok daha ucuz hale getirir.

**Ne yapar?**
- **Hızlı patlama hesabı:** Vanilla'nın 1352 ışınlı hesabı yerine çok daha az blok okuyan algoritmalar.
- **Özdeş TNT birleştirme:** Konumu, hızı ve fitili aynı olan TNT'ler tek entity olur (birebir sonuç).
- **Yığın patlama:** k özdeş patlama tek seferde hesaplanır.
- **Yoğun patlama gruplama (Paper).**
- **Otomatik uyum:** TPS düşünce sertleşir, toparlanınca gevşer.
- **Zaman bütçesi:** Dev patlamalar birkaç tick'e yayılır, sunucu takılmaz.
- **İstemci FPS (Fabric):** Patlama partikülü ve çizilen TNT sınırı.
- **Oyun içi ayarlar:** `/tntopt` menüsü (Paper), Mod Menu ekranı (Fabric).

**Dürüst notlar:** WAVEFRONT krateri vanilla'ya yakın ama birebir değildir (birebir için `RAY_CACHE`). Paper'da hasar/itme yaklaşıktır. Fabric'te blok kaldırma ve entity hasarı vanilla'da kalır.

---

Bağlantılar: Kaynak kod ve README → GitHub · Hata bildirimi → GitHub Issues
Galeri için görseller: mod ikonu, Paper `/tntopt` menüsü, Mod Menu ekranı, spark önce/sonra grafiği
