# tools/

Sandbox'ta (Paper/Minecraft jar'ları ve internet yokken) yapılabilen doğrulamalar:

```bash
# 1) Çekirdek (common) derleme + otomatik test (33 kontrol, çeviri tutarlılığı dahil)
java tools/Compile.java /tmp/tnt-out common/src
java -cp /tmp/tnt-out dev.tntoptimizer.core.SelfTest        # çıkış kodu 0 = hepsi geçti

# 2) Statik denetim: sözdizimi ve sınıflar arası uyumsuzluk (harici sınıf eksiklikleri beklenen)
java tools/Check.java paper   common/src/main paper/src/main
java tools/Check.java fabric  common/src/main fabric/src/main
java tools/Check.java folia   common/src/main "paper/src/main/java!TntOptimizerPlugin.java!Explosions.java!SettingsGui.java!PaperProbe.java" paperfolia/src/main
```

Sonuçta "DİĞER HATALAR" yalnızca `@Override` (eksik üst sınıf) kaynaklıysa temizdir. Gerçek derleme GitHub Actions'ta yapılır.
