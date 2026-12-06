# TNT Optimizer (Minecraft Java 26.1.2)

İki ayrı jar üretir:

| Dosya | Nereye |
|---|---|
| `TNTOptimizer-Paper-x.y.z.jar` | Paper sunucusu → `plugins/` |
| `TNTOptimizer-Fabric-x.y.z.jar` | Fabric sunucu veya istemci → `mods/` (Mod Menu önerilir) |

## GitHub'dan derleme ve release
1. Projeyi GitHub'a yükle (main dalına push).
2. "Build & Release" çalışır ve her push'ta iki AYRI release oluşur: **Paper #N** ve **Fabric #N**.
   Her release yalnızca kendi jar'ını içerir.

## Nasıl hızlandırıyor?
- Hiçbir patlama iptal edilmez. Vanilla'nın 1352 ışınlı hesabı yerine:
  - **WAVEFRONT**: enerji bloktan bloğa yayılır, her blok bir kez okunur (küçük patlamada en hızlı).
  - **RAY_CACHE**: vanilla ile aynı ışınlar, tekrar eden dünya okumaları atlanır (birebir krater).
  - **AUTO** (varsayılan): güç ≤ 5 ise WAVEFRONT, büyükse RAY_CACHE. Büyük patlamalarda ışın sayısı güce göre artar.
- Paper: blok kaldırma tick'lere yayılır (`blocks-per-tick`), droplar birleştirilir, ses/partikül sınırlanır.
- Fabric: vanilla patlama kodu aynen çalışır, sadece "hangi bloklar" hesabı değişir. İstemcide patlama partikülleri sınırlanır (FPS).

## Ayarlar
- Paper: `/tntopt` (menü), `/tntopt reload`, `/tntopt stats` — yetki: `tntoptimizer.admin`
- Fabric: Mod Menu → TNT Optimizer → ayarlar. Dosya: `config/tntoptimizer.json`

## Bilinen farklar
- WAVEFRONT krateri vanilla'dan yaklaşık olarak farklıdır (rastgelelik yok). Birebir istersen `RAY_CACHE`.
- Paper tarafında hasar/itme vanilla formülünün yaklaşığıdır (korumalı zırh/büyü etkisi yok).
