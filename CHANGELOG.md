# Changelog / Değişiklik günlüğü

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
