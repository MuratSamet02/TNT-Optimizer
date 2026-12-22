# Changelog / Değişiklik günlüğü

## 1.8.1 — Folia derleme düzeltmesi
- `paperfolia` kaynak kümesinden `ApiImpl.java` çıkarıldı (`Explosions`'a bağlı olduğu için Folia'da derlenmiyordu; `cannot find symbol Explosions`). Düzeltme Actions logundaki hataya dayanır, yeniden derleme bekleniyor

## 1.8.0 — Fabric duman testi ve yoğun patlama erteleme
- C1 (Fabric): `tools/smoke-fabric.sh` + `checks.yml` işi `fabric-smoke`: Fabric meta API'siyle 26.1.2 sunucusu, mod yüklenir, 5 TNT patlatılır; `Done`, `config/tntoptimizer.json` oluşması, zorunlu mixin/stack trace hatası yokluğu denetlenir; isteğe bağlı mixin uyarıları özete yazılır. Deneysel (`continue-on-error`), doğrulanmadı
- Fabric yoğun patlama **erteleme** (`denseDefer`, varsayılan **false**, `denseDeferThreshold` 24): tick başına eşiği aşan TNT patlamaları iptal edilmez, sonraki tick'lerin sonunda (tick başına ≤ eşik) gerçekleştirilir. Bu GRUPLAMA değildir (Paper'daki gibi tek hesap + itme toplama yok); Fabric'te gerçek gruplama için `ServerExplosion` iç yapısı (itme/paket) ölçülüp doğrulanmadan yapılmaz. Kazanç ölçülmedi
- `ROADMAP.md` güncellendi

## 1.7.0 — D: yayın
- D1: `update-check.enabled` / `update-check.repo` ("sahip/depo"; varsayılan kapalı): GitHub releases API'si asenkron, 12 saatte bir; yalnızca log + `tntoptimizer.admin` yetkililere bildirir, indirme yapmaz; 5 dil
- D2: `.github/workflows/publish.yml`: yalnızca elle (`workflow_dispatch`) veya `publish-v*` etiketiyle; release'teki jar'ları Modrinth (mc-publish v3.3) ve Hangar'a (resmî `hangar-publish-plugin` 0.1.2, izole `tools/publish`) yükler; eksik secret/değişken olan hedef atlanır. Kurulum: `docs/PUBLISHING.md`. Doğrulanmadı
- D3: `docs/site/` çok dilli (en, tr, de, es, ru) tanıtım sitesi + `pages.yml`; benchmark bölümünde bilerek sayı yok (ölçüm araziye bağlı)
- D4: `tools/release-notes.py` release notlarını `CHANGELOG.md` bölümünden üretir (`build.yml` → `body_path`)

## 1.6.0 — B: entegrasyonlar
- B1: `dev.tntoptimizer.api.TntOptimizerApi` (`ServicesManager`): `getScale/getTps/isActive/getStats/addExemption/removeExemption`. İsteğe bağlı olay eklenmedi
- B2/B3: yeni **ayrı** modül `paperintegrations` (`-Pintegrations=true`, `continue-on-error`) → `TNTOptimizer-Integrations-<v>.jar` ek eklentisi: PlaceholderAPI genişletmesi (`%tntopt_scale|tps|fast|grouped|merged|deferred|removed|queue|tracked%`) ve WorldGuard bayrağı `tnt-optimizer` (deny = o bölgede vanilla yolu; WG'nin kendi korumaları `EntityExplodeEvent` ile sürer). Ana jar'a bağımlılık eklenmedi
- Sürümler: PlaceholderAPI 2.11.7 (repo.helpch.at), WorldGuard 7.0.18 (maven.enginehub.org; 26.1–26.3 destekli); koordinatlar doğrulanmadı, `-PpapiVersion`/`-PwgVersion` ile değişir. Derleme/çalışma doğrulanmadı

## 1.5.3 — A2: Fabric blok kaldırma erteleme (deneysel)
- Ayrı, zorunlu olmayan `tntoptimizer.blocks.mixins.json`: `ServerExplosion.interactWithBlocks` (mojmap, 1.21.4–1.21.11'de doğrulandı; 26.1.2'de varsayım) HEAD'inde büyük liste bölünür; ilk `deferBlocksPerTick` blok hemen, kalanı `MinecraftServer.tickServer` sonunda kuyruktan işlenir. Vanilla mantığı değişmeden çağrılır
- `config/tntoptimizer.json`: `deferBlocks` (varsayılan **false**), `deferBlocksPerTick` (20000). Kısıt: ateşli patlamada ertelenen bloklara ateş yerleşmeyebilir. Kazanç ölçülmedi, derleme/çalışma doğrulanmadı; ölçmeden varsayılan yapılmaz

## 1.5.2 — A4: maruz kalma önbelleği
- Bir patlamada ≥8 entity varsa, birebir aynı konum+boydaki entity'ler (yığılmış mob/eşya) için ışın hesabı bir kez yapılır; sonuç aynı (yaklaşım yok). TNT entity'leri zaten ışınsız. **Kazanç ölçülmedi** (sunucu gerekir); yalnızca yığılmış entity'li durumlarda etkili

## 1.5.1 — A3: oyun kuralları
- Paper motoru blok düşürme kuralını (26.1: `GameRules.BLOCK_DROPS`; eski: `DO_TILE_DROPS`) ve `TNT_EXPLOSION_DROP_DECAY`'i okur (yansıma; bulunamazsa vanilla varsayılanı). `respect-gamerules` (varsayılan true). Doğrulanmadı

## 1.5.0 — A1: muaf dünya ve bypass
- `worlds.mode` (blacklist|whitelist) + `worlds.list`; `/tntopt worlds [mode|add|remove]`; muaf dünyada patlama tamamen vanilla yolundan gider (birleştirme/gruplama/hızlı motor yok)
- `tntoptimizer.bypass` (varsayılan: kimse, op dahil değil): bu yetkili oyuncunun tutuşturduğu TNT vanilla yolundan gider (zincirleme TNT, kaynağı kaydedildiği sürece aynı). 5 dilde mesajlar. Paper ve Folia. Derleme/çalışma doğrulanmadı

## 1.4.4 — C3: SelfTest genişletildi
- Altın krater (6 sabit değer), fuzz (60 rastgele arazi: RAY_CACHE = vanilla, okuma ≤ vanilla), değişmezler (hava/dünya dışı/yarıçap dışı blok yok, deterministik), dünya sınırı, güçle monotonluk, WAVEFRONT ≤ güç 5 yakınlığı
- Altın değerler 1.4.3 çıktısıdır (gerileme alarmı); kasıtlı algoritma değişikliğinde güncellenmeli

## 1.4.3 — C2: konsoldan bench
- `/tntopt bench <dünya> <x> <y> <z> [güç] [tekrar]` konsoldan çalışır (oyuncu söz dizimi aynı); konsolda makine okunur `BENCH_RESULT` satırı basılır; 5 dilde yeni mesajlar
- `smoke-paper.sh`: bench sonuç tablosu `GITHUB_STEP_SUMMARY`'ye; RAY_CACHE okuma azalması < `BENCH_MIN_RATIO` (2.0) veya krater vanilla'dan farklıysa başarısız. Eşik tahmini, doğrulanmadı

## 1.4.2 — C1: Paper duman testi
- `tools/smoke-paper.sh` + `checks.yml` işi `paper-smoke`: Paper 26.1.2'yi Fill v3 ile indirir, eklentiyi yükler, 5 TNT patlatır; etkinleşme, hata/stack trace yokluğu ve `stats` sayaçları > 0 denetlenir. Deneysel (`continue-on-error`), doğrulanmadı

## 1.4.1 — NeoForge derleme düzeltmesi
- `neoforge/build.gradle.kts`: `neoForge { version.set(...) }` Kotlin DSL'de proje `version` değerine çözülüp derleme hatası veriyordu; `this.version.set(...)` ile düzeltildi (yalnızca deneysel NeoForge modülü; ana derleme etkilenmedi)

## 1.4.1 — NeoForge derleme düzeltmesi
- `neoforge/build.gradle.kts`: `neoForge { version }` String olduğu için `.set()` çağrısı derlenmiyordu; atama (`version = ...`) kullanıldı. Doğrulanmadı (Actions bekleniyor)

## 1.4.0 — Çok dil desteği (i18n)
- **Paper/Folia:** tüm mesajlar ve oyun içi menü 5 dilde: English, Türkçe, Deutsch, Español, Русский. `language: auto` (varsayılan) = her oyuncuya kendi istemci diliyle; `/tntopt lang <auto|en|tr|de|es|ru>` ve menüdeki dil düğmesiyle değiştirilebilir
- **Mod (Fabric/NeoForge/Forge):** ayar ekranı Minecraft'ın kendi dil dosyalarını kullanır (`assets/tntoptimizer/lang/*.json`), oyunun diline otomatik uyar; Mod Menu özet/açıklama çevirileri dahil
- `config.yml` açıklamaları, `plugin.yml` ve mod açıklamaları evrensel olması için İngilizce
- Testler: çeviri tablosunun eksiksizliği ve `{n}` yer tutucu tutarlılığı (`I18n.problems()`), mod dil dosyaları denetimi (CI)
- Yeni dil eklemek için `docs/TRANSLATING.md`

## 1.3.0 — bStats (isteğe bağlı) ve Forge (deneysel)
- **bStats** desteği: `paperstats` modülü bStats'ı `dev.tntoptimizer.shaded.bstats` altına taşıyarak (relocation) paketler. Derleme başarılıysa release'teki Paper jar bStats'lıdır, değilse normal jar kullanılır. `metrics-plugin-id: 0` (varsayılan) iken hiçbir veri gönderilmez
- **Forge 26.1.2** (deneysel, `forge`, yalnızca `-Pforge=true`): Fabric kaynağını paylaşır; ForgeGradle 7 yapılandırması doğrulanmadı

## 1.2.0 — Kanıt komutu ve yeni platformlar (deneysel)
- `/tntopt bench [güç] [tekrar]`: dünyayı değiştirmeden, bulunduğun yerde vanilla tarzı hesap ile `RAY_CACHE` / `WAVEFRONT` karşılaştırması (süre, dünya okuma sayısı, krater)
- Çekirdek testi: `RAY_CACHE`, vanilla ışın hesabıyla birebir aynı sonucu veriyor; dünya okumasını ~2-3 kat azaltıyor
- **NeoForge 26.1.2** deneysel modül (`neoforge`, yalnızca `-Pneoforge=true`) ve ayrı pre-release
- **Folia** deneysel sade eklenti (`paperfolia`, yalnızca `-Pfolia=true`): bölge-farkında motor; GUI, gruplama, birleştirme, otomatik uyum yok

## 1.1.3 — Release akışı
- Her yüklemede yalnızca **bir Paper** ve **bir Fabric** release'i kalır; eskileri otomatik silinir, en yenisi konur
- Sürüm numarası release adında, etiketinde (`paper-vX.Y.Z`, `fabric-vX.Y.Z`), açıklamasında ve jar adlarında yer alır
- Derleme başarısız olursa mevcut release'ler silinmez

## [Yayınlanmamış / Unreleased]
- `tools/` (çekirdek testi ve statik denetim yardımcıları) ve `docs/NEW_CHAT_PROMPT.md` (yeni sohbet için devam promptu)
- Release'lere eski sürüm (1.21.x) jar'ları **deneysel** ek dosya olarak ekleniyor; derlenmeyenler uyarıyla atlanır
- Çekirdek için bağımlılıksız otomatik test (`SelfTest`) ve CI kontrolü
- Eski Paper (1.21.x) ve Fabric (1.21.x) için **deneysel** derlemeler (`paper121`, `fabric121`; yalnızca `-Plegacy=true` ile, ana derlemeyi etkilemez)
- Ön ayarlar: `/tntopt preset <vanilla|balanced|performance|lowend>` ve Fabric ayar ekranında ön ayar düğmesi
- Hata bildirim şablonları, tanıtım ve benchmark belgeleri

## 1.1.2 — Vanilla'ya sadakat (Paper)
- Suya gömülü (waterlogged) bloklar, deniz otu, kelp ve kabarcık sütunu artık vanilla gibi 100 patlama direnci sayılıyor (TNT topu/su kalkanı düzenekleri)
- Kaldırılan blokların yerinde kalan komşuları fizik güncellemesi alıyor: kum düşer, sıvı kratere akar, meşale/redstone düşer. Maliyet için yalnızca krater yüzeyi güncelleme yollar

## 1.1.1 — Kararlılık
- Bir tick'te harcanan süre sınırlandı (`tick-time-budget-ms`); dev patlamalar birkaç tick'e yayılır
- Patlamanın verdiği en yüksek hız sınırlandı (`max-velocity`)
- Tablo, item frame, display, marker, interaction entity'lerine hız verilmiyor
- Blok kaldırırken boşaltılmış chunk zorla yüklenmiyor
- `/tntopt debug` teşhis komutu; tick içi hatalar log'a yazılıp eklenti çalışmaya devam ediyor
- Fabric: birleşen TNT'nin art arda patlama döngüsüne süre sınırı

## 1.1.0 — Yığın hesap, gruplama, uyum
- Özdeş TNT'lerin toplu (yığın) hesabı: birebir ardışık sonuç, çok daha hızlı
- Özdeş TNT birleştirme (Paper ve Fabric)
- Yoğun patlama gruplama (Paper)
- Otomatik uyum (TPS'e göre)
- Fabric: istemci TNT çizim sınırı ve mesafeye göre partikül kesme, genişletilmiş Mod Menu ekranı
- Mod ikonu

## 1.0.0 — İlk sürüm
- Hızlı patlama çekirdeği (WAVEFRONT / RAY_CACHE / AUTO)
- Paper eklentisi (GUI menü) ve Fabric modu (Mod Menu)
