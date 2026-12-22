# tools/

Sandbox'ta (Paper/Minecraft jar'ları ve internet yokken) yapılabilen doğrulamalar:

```bash
# 1) Çekirdek (common) derleme + otomatik test (~50 kontrol: altın krater, fuzz, değişmezler, çeviri tutarlılığı)
java tools/Compile.java /tmp/tnt-out common/src
java -cp /tmp/tnt-out dev.tntoptimizer.core.SelfTest        # çıkış kodu 0 = hepsi geçti

# 2) Statik denetim: sözdizimi ve sınıflar arası uyumsuzluk (harici sınıf eksiklikleri beklenen)
java tools/Check.java paper   common/src/main paper/src/main
java tools/Check.java fabric  common/src/main fabric/src/main
java tools/Check.java folia   common/src/main "paper/src/main/java!TntOptimizerPlugin.java!Explosions.java!SettingsGui.java!PaperProbe.java" paperfolia/src/main
```

Sonuçta "DİĞER HATALAR" yalnızca `@Override` (eksik üst sınıf) kaynaklıysa temizdir. Gerçek derleme GitHub Actions'ta yapılır.

## CI duman testi (internet gerekir, sandbox'ta çalışmaz)
`tools/smoke-paper.sh <paper-jar> [mc]` — Paper'ı Fill v3'ten indirip gerçek sunucuda eklentiyi sınar (`checks.yml` → `paper-smoke`).

## Yayın araçları
- `release-notes.py <sürüm> <build>` — CHANGELOG.md'den release notları (build.yml, publish.yml kullanır)
- `publish/` — yalnızca Hangar yüklemesi için izole Gradle projesi (docs/PUBLISHING.md)

`smoke-fabric.sh <mod-jar> [mc]` — Fabric sunucusunda duman testi (`checks.yml` → `fabric-smoke`).
