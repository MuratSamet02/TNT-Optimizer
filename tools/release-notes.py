#!/usr/bin/env python3
"""Release notlarını CHANGELOG.md'den üretir (D4).
Kullanım: python3 tools/release-notes.py <sürüm> <build-no>   -> release-notes-{paper,fabric,neoforge,forge}.md
Sürüm bölümü yoksa genel bir not yazılır; iş akışı asla bu yüzden başarısız olmaz."""
import re
import sys

version = sys.argv[1] if len(sys.argv) > 1 else "0"
run = sys.argv[2] if len(sys.argv) > 2 else "0"

try:
    text = open("CHANGELOG.md", encoding="utf-8").read()
except OSError:
    text = ""
m = re.search(r"^## " + re.escape(version) + r"\b.*?$(.*?)(?=^## |\Z)", text, re.S | re.M)
title = re.search(r"^## (" + re.escape(version) + r"\b.*)$", text, re.M)
changes = m.group(1).strip() if m else "Değişiklikler için `CHANGELOG.md` dosyasına bak."
heading = "### " + (title.group(1) if title else "v" + version)

V = f"**v{version}** (build #{run})"
heads = {
    "paper": f"""TNT Optimizer — **Paper** eklentisi · {V}
- `TNTOptimizer-Paper-{version}.jar` → Minecraft **26.1.2** (ana sürüm)
- `TNTOptimizer-Paper-1.21.x-{version}.jar` → eski sürümler, **deneysel** (doğrulanmadı)
- `TNTOptimizer-Folia-{version}.jar` → **Folia**, deneysel ve sade (GUI/gruplama/birleştirme yok)
- `TNTOptimizer-Integrations-{version}.jar` → isteğe bağlı **PlaceholderAPI + WorldGuard** eklentisi (deneysel, ana jar'ın yanına at)

`plugins/` klasörüne at.""",
    "fabric": f"""TNT Optimizer — **Fabric** modu · {V}
- `TNTOptimizer-Fabric-{version}.jar` → Minecraft **26.1.2** (ana sürüm)
- `TNTOptimizer-Fabric-1.21.x-{version}.jar` → eski sürümler, **deneysel** (doğrulanmadı)

`mods/` klasörüne at. Mod Menu önerilir.""",
    "neoforge": f"""TNT Optimizer — **NeoForge** modu · {V} — **DENEYSEL, doğrulanmadı**
- `TNTOptimizer-NeoForge-{version}.jar` → Minecraft **26.1.2**

`mods/` klasörüne at. Ayar ekranı: mod listesinde "Config". Dosya: `config/tntoptimizer.json`.""",
    "forge": f"""TNT Optimizer — **Forge** modu · {V} — **DENEYSEL, doğrulanmadı**
- `TNTOptimizer-Forge-{version}.jar` → Minecraft **26.1.2** (Forge 64.x)

`mods/` klasörüne at. Ayar dosyası: `config/tntoptimizer.json` (bu sürümde oyun içi ayar ekranı yok).""",
}
for kind, head in heads.items():
    with open(f"release-notes-{kind}.md", "w", encoding="utf-8") as f:
        f.write(f"{head}\n\n{heading}\n{changes}\n\nTüm geçmiş: `CHANGELOG.md`\n")
print("release notes:", version, "changelog bölümü", "bulundu" if m else "YOK")
