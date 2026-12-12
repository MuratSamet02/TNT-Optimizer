# Yayın ve tanıtım kontrol listesi

## Her sürümde
1. `gradle.properties` içindeki `version` değerini artır, `CHANGELOG.md`'yi güncelle.
2. Çekirdek testleri (`checks.yml`) ve derlemeler yeşil mi?
3. Sunucuda gerçek TNT düzeneğiyle dene, `/tntopt debug` çıktısında tick süreleri makul mü?
4. `main`'e yükle → Paper ve Fabric release'leri otomatik oluşur.

## Nerede yayınlanır?
- **Modrinth** (Paper + Fabric ayrı dosya): `docs/MODRINTH.md` metni, ikon (`icon`), ekran görüntüleri.
- **Hangar** (Paper): `docs/HANGAR.md`.
- **CurseForge** (isteğe bağlı, Fabric modu).
- SpigotMC: Paper'a özel API kullandığımız için **Paper** olarak işaretleyin; Spigot'ta çalışmaz.

## Güven veren sayfa için
- Gerçek ölçümler (`docs/BENCHMARK.md`) ve spark rapor bağlantıları.
- Ekran görüntüleri: `/tntopt` menüsü, Mod Menu ekranı, önce/sonra grafik; mümkünse kısa video.
- Net sınırlar bölümü (README'deki "Bilinen farklar"). Dürüst sayfa daha çok güven kazanır.
- Hata bildirimlerine hızlı yanıt, her düzeltmede changelog.
- Topluluklara (Discord/Reddit) abartısız, ölçümlü duyuru.
