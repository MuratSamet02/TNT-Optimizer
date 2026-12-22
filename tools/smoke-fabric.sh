#!/usr/bin/env bash
# Fabric duman testi: Fabric sunucusu açar, modu yükler, TNT patlatır, log'u ve ayar dosyasını denetler.
# Kullanım: tools/smoke-fabric.sh <mod.jar> [mc-sürümü]   (gerekir: curl, jq, java 25)
set -uo pipefail
JAR=$(realpath "$1"); MC="${2:-26.1.2}"
UA="TNT-Optimizer-CI (https://github.com/${GITHUB_REPOSITORY:-local}/)"
OUT="${SMOKE_OUT:-$PWD/smoke-out}"; mkdir -p "$OUT"; OUT=$(realpath "$OUT")
W=$(mktemp -d); cd "$W" || exit 2
LOG="$W/server.log"
sum() { [ -n "${GITHUB_STEP_SUMMARY:-}" ] && echo "$1" >> "$GITHUB_STEP_SUMMARY"; echo "$1"; }
kill_server() { [ -n "${PID:-}" ] && kill "$PID" 2>/dev/null || true; }
fail() { sum "❌ Fabric duman testi başarısız: $1"; [ -f "$LOG" ] && { cp "$LOG" "$OUT/server.log"; tail -n 60 "$LOG"; }; kill_server; exit 1; }

# 1) Fabric sunucu başlatıcısı (meta API)
LOADER=$(curl -fsS -H "User-Agent: $UA" "https://meta.fabricmc.net/v2/versions/loader/$MC" | jq -r 'first(.[] | select(.loader.stable==true) | .loader.version) // .[0].loader.version // empty') || fail "Fabric meta (loader) erişilemedi"
INSTALLER=$(curl -fsS -H "User-Agent: $UA" "https://meta.fabricmc.net/v2/versions/installer" | jq -r 'first(.[] | select(.stable==true) | .version) // .[0].version // empty') || fail "Fabric meta (installer) erişilemedi"
[ -n "$LOADER" ] && [ -n "$INSTALLER" ] || fail "Fabric loader/installer sürümü bulunamadı ($MC)"
curl -fsSL -H "User-Agent: $UA" -o server.jar "https://meta.fabricmc.net/v2/versions/loader/$MC/$LOADER/$INSTALLER/server/jar" || fail "Fabric sunucu jar'ı indirilemedi"
echo "Fabric loader $LOADER, installer $INSTALLER"

# 2) Hazırlık
echo "eula=true" > eula.txt
printf '%s\n' online-mode=false server-port=25598 view-distance=2 simulation-distance=2 spawn-protection=0 > server.properties
mkdir -p mods && cp "$JAR" mods/

# 3) Başlat
mkfifo in; exec 3<>in
java -Xmx1G -jar server.jar nogui < in > "$LOG" 2>&1 &
PID=$!
cmd() { echo "$1" >&3; }
wait_for() { for _ in $(seq 1 "$2"); do grep -qE "$1" "$LOG" && return 0; kill -0 "$PID" 2>/dev/null || return 1; sleep 1; done; return 1; }
wait_for 'Done \(' 300 || fail "sunucu 'Done' demedi (zorunlu mixin hatası olabilir)"

# 4) Senaryo
cmd "forceload add 0 0"
sleep 3
cmd "fill -3 100 -3 3 100 3 minecraft:stone"
sleep 1
for i in 1 2 3 4 5; do cmd "summon minecraft:tnt 0 101 0"; done
sleep 12
cmd "stop"
for _ in $(seq 1 90); do kill -0 "$PID" 2>/dev/null || break; sleep 1; done
kill_server
cp "$LOG" "$OUT/server.log"

# 5) Denetim
grep -qiE "tntoptimizer" "$LOG" || fail "mod yüklenenler arasında görünmüyor"
[ -f "$W/config/tntoptimizer.json" ] || fail "config/tntoptimizer.json oluşmadı (mod başlatılamadı)"
BAD=$(grep -nE "Critical injection failure|InvalidInjectionException|MixinTransformerError|Mixin apply for mod tntoptimizer failed|^\s+at dev\.tntoptimizer|\[TNTOptimizer\].*(hata|Hızlı hesaplama)" "$LOG" | head -20)
[ -z "$BAD" ] || fail $'mixin/mod hatası:\n'"$BAD"
WARN=$(grep -nE "tntoptimizer.*(WARN|failed)|\[mixin\].*tntoptimizer" "$LOG" | head -5)
[ -z "$WARN" ] || sum $'⚠️ Uyarılar (isteğe bağlı mixin devre dışı kalmış olabilir):\n'"$WARN"
sum "✅ Fabric $MC duman testi geçti (loader $LOADER)"
