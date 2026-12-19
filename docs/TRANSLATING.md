# Çeviri rehberi / Translating

TNT Optimizer şu dillerde gelir: **English, Türkçe, Deutsch, Español, Русский**.
Çevirilerde hata gördüysen veya yeni dil eklemek istiyorsan pull request aç!

## 1) Paper / Folia (sunucu mesajları ve oyun içi menü)
Dosya: `common/src/main/java/dev/tntoptimizer/core/I18n.java`

1. `Lang` enum'una dili ekle, örn. `FR("fr", "Français")`.
2. Dosyadaki **her** `p("anahtar", en, tr, de, es, ru)` çağrısının sonuna yeni dilin çevirisini ekle (sütun sırası enum sırasıyla aynıdır).
3. `{0}`, `{1}` gibi yer tutucuları aynen koru (sayıları/yerlerini çevirmede değiştirme, sıra değişebilir).
4. `config.yml` doğrulaması ve `/tntopt lang` için `I18n.isValidSetting` otomatik tanır; `SettingsGui` içindeki `LANGS` dizisine ve `TntOptimizerPlugin`/`TntOptimizerFolia` içindeki tab tamamlamaya kodu ekle.
5. Test: `javac` ile `common` derlenir ve `SelfTest` çalışır; `I18n.problems()` eksik çeviri veya uyumsuz yer tutucu varsa hata verir (CI de çalıştırır).

Çeviri yoksa İngilizce gösterilir.

## 2) Mod (Fabric / NeoForge / Forge)
Dosyalar: `fabric/src/main/resources/assets/tntoptimizer/lang/<dil>_<ülke>.json` (örn. `fr_fr.json`).

1. `en_us.json` dosyasını kopyala, adını Minecraft dil koduna göre değiştir (`fr_fr`, `pt_br`, `ja_jp`, `zh_cn`...).
2. Değerleri çevir; `%s` yer tutucularını ve anahtarları **değiştirme**.
3. Oyun dili o dile ayarlıysa ayar ekranı kendiliğinden çevrilir; bulunmayan dilde `en_us` gösterilir.
4. CI, tüm dil dosyalarında anahtar eksiği ve `%s` sayısı uyumsuzluğunu denetler.

---

TNT Optimizer ships in **English, Türkçe, Deutsch, Español, Русский**. See the steps above (the code and file names are the same).
Pull requests with fixes or new languages are very welcome.
