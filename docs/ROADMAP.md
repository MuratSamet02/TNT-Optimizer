# Yol haritası ve destek durumu

| Hedef | Durum |
|---|---|
| Paper 26.1.2 | ✅ Çalışıyor (kullanıcı testi: hızlı; kararlılık çalışması sürüyor) |
| Fabric 26.1.2 | ✅ Derleniyor; ayrıntılı oyun içi test bekliyor |
| Paper 1.21.x | 🧪 Deneysel derleme (`checks.yml`), jar'lar Actions artifact'ında |
| Fabric 1.21.x | 🧪 Deneysel derleme (`checks.yml`, `fabric121` modülü); Actions artifact'ında, doğrulanmadı |
| Folia | 🧪 Deneysel sade sürüm (`paperfolia`): bölge-farkında motor; GUI/gruplama/birleştirme/uyum yok, canlı test edilmedi |
| NeoForge 26.1.2 | 🧪 Deneysel modül (`neoforge`), derlenirse ayrı pre-release; canlı test edilmedi |
| Forge 26.1.2 | 🧪 Deneysel modül (`forge`), derlenirse ayrı pre-release; ForgeGradle 7 yapılandırması doğrulanmadı, ayar ekranı yok |
| Fabric'e yoğun patlama gruplama | ⏳ Planlı |
| bStats (kullanım istatistiği) | 🧪 `paperstats` modülü (Shadow 9.4.1 ile relocation); derlenirse release jar'ı bStats'lı. Veri göndermek için bstats.org'dan alınan kimlik `metrics-plugin-id`'ye yazılmalı |

Sıra: önce 26.1.2 kararlılığı ve ölçümler → eski Paper → Fabric 1.21.x → Folia → NeoForge.
