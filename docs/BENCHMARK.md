# Benchmark rehberi (kanıt = güven = indirme)

Sayfamızı en çok **tekrarlanabilir önce/sonra ölçümler** büyütür. Abartı yerine ölçüm paylaşın.

## Hızlı yol: `/tntopt bench` (Paper)
Dünyayı **değiştirmeden**, bulunduğun yerde vanilla tarzı hesap ile bizim algoritmaları karşılaştırır:
`/tntopt bench [güç] [tekrar]` (örn. `/tntopt bench 4 50`). Çıktıda süre (µs), dünya okuma sayısı, krater büyüklüğü ve hız çarpanı görünür.
İlk çalıştırmada JIT ısınması yüzünden sonuçlar biraz kötü çıkabilir, komutu iki kez çalıştır. Ekran görüntüsünü sayfada paylaşabilirsin.
Bu komut yalnızca patlama *hesabını* ölçer; sunucudaki gerçek kazanç için aşağıdaki spark yöntemini kullan.

## Hazırlık
- Aynı dünya, aynı TNT düzeneği (örn. 10.000 TNT küp / TNT topu / duper), aynı donanım.
- [spark](https://spark.lucko.me/) eklentisi kurulu olsun.

## Adımlar
1. **Eklentisiz (vanilla) ölçüm:** `config.yml` içinde `enabled: false` yapıp `/tntopt reload` (veya eklentiyi kaldır).
2. `/spark profiler start` → TNT'yi patlat → patlama bitince `/spark profiler stop`. Ayrıca `/spark tps` ve `/spark health` çıktısını kaydet.
3. **Eklentiyle ölçüm:** `enabled: true` + `/tntopt reload`, aynı düzeneği tekrar kur ve aynı adımları uygula.
4. Eklentiyle: patlamadan hemen sonra `/tntopt debug` çıktısını da kaydet.
5. İstemci tarafı için F3 ekranındaki FPS değerini (vanilla / Fabric modlu) not et.

## Sonuç tablosu (şablon)

| Senaryo | Mod | En düşük TPS | En yüksek MSPT | Lag süresi (sn) | İstemci FPS |
|---|---|---|---|---|---|
| 10k TNT küp | vanilla | | | | |
| 10k TNT küp | TNT Optimizer | | | | |
| TNT topu | vanilla | | | | |
| TNT topu | TNT Optimizer | | | | |

## Paylaşırken şunları yaz
Donanım (CPU/RAM), Minecraft ve Paper sürümü, eklenti sürümü, `config.yml`, TNT sayısı ve düzeni, spark rapor bağlantıları. Kötü sonuçları da paylaşın; darboğazı birlikte buluruz.
