# TNT Optimizer (Minecraft Java 26.1.2)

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
