#!/usr/bin/env bash
# Paper duman testi: gerçek Paper sunucusu açar, eklentiyi yükler, TNT patlatır, log'u denetler.
# Kullanım: tools/smoke-paper.sh <eklenti.jar> [mc-sürümü]   (gerekir: curl, jq, java 25)
set -uo pipefail
JAR=$(realpath "$1"); MC="${2:-26.1.2}"
UA="TNT-Optimizer-CI (https://github.com/${GITHUB_REPOSITORY:-local}/)"
OUT="${SMOKE_OUT:-$PWD/smoke-out}"; mkdir -p "$OUT"; OUT=$(realpath "$OUT")
W=$(mktemp -d); cd "$W" || exit 2
LOG="$W/server.log"
sum() { [ -n "${GITHUB_STEP_SUMMARY:-}" ] && echo "$1" >> "$GITHUB_STEP_SUMMARY"; echo "$1"; }
fail() { sum "❌ Paper duman testi başarısız: $1"; [ -f "$LOG" ] && { cp "$LOG" "$OUT/server.log"; tail -n 60 "$LOG"; }; kill_server; exit 1; }
kill_server() { [ -n "${PID:-}" ] && kill "$PID" 2>/dev/null || true; }

# 1) Paper indir (Fill v3; STABLE yoksa ilk derleme)
B=$(curl -fsS -H "User-Agent: $UA" "https://fill.papermc.io/v3/projects/paper/versions/$MC/builds") || fail "Fill API erişilemedi"
URL=$(echo "$B" | jq -r 'first(.[] | select(.channel=="STABLE") | .downloads."server:default".url) // first(.[] | .downloads."server:default".url) // empty')
[ -n "$URL" ] || fail "Paper $MC için indirme adresi yok"
curl -fsSL -H "User-Agent: $UA" -o paper.jar "$URL" || fail "Paper indirilemedi"
echo "Paper: $URL"

# 2) Sunucu hazırlığı
echo "eula=true" > eula.txt
printf '%s\n' online-mode=false server-port=25599 view-distance=2 simulation-distance=2 spawn-protection=0 > server.properties
mkdir -p plugins && cp "$JAR" plugins/

# 3) Başlat (stdin = fifo)
mkfifo in; exec 3<>in
java -Xmx1G -jar paper.jar nogui < in > "$LOG" 2>&1 &
PID=$!
cmd() { echo "$1" >&3; }
wait_for() { # desen, saniye
  for _ in $(seq 1 "$2"); do grep -qE "$1" "$LOG" && return 0; kill -0 "$PID" 2>/dev/null || return 1; sleep 1; done; return 1
}
wait_for 'Done \(' 300 || fail "sunucu 'Done' demedi"

# 4) Senaryo
cmd "tntopt lang en"
cmd "forceload add 0 0"
sleep 3
cmd "fill -3 100 -3 3 100 3 minecraft:stone"
sleep 1
for i in 1 2 3 4 5; do cmd "summon minecraft:tnt 0 101 0"; done
sleep 12
cmd "tntopt stats"
cmd "tntopt debug"
sleep 2
# C2: konsoldan bench (kayalık içinde küçük boşluk; dünya yüklü olmalı)
cmd "forceload add 48 48 80 80"
sleep 3
cmd "fill 54 90 54 74 110 74 minecraft:stone"
cmd "fill 63 99 63 65 101 65 minecraft:air"
sleep 1
cmd "tntopt bench world 64 100 64 4 30"
wait_for 'BENCH_RESULT' 90
sleep 1
cmd "stop"
for _ in $(seq 1 90); do kill -0 "$PID" 2>/dev/null || break; sleep 1; done
kill_server
cp "$LOG" "$OUT/server.log"

# 5) Denetim
grep -qi "Enabling TNTOptimizer" "$LOG" || fail "eklenti etkinleştirilmedi"
BAD=$(grep -nE "Could not load .*TNTOptimizer|Error occurred while enabling TNTOptimizer|^\s+at dev\.tntoptimizer|\[TNTOptimizer\].*(WARN|ERROR|SEVERE)" "$LOG" | head -20)
[ -z "$BAD" ] || fail $'eklenti kaynaklı hata/uyarı:\n'"$BAD"
STATS=$(grep -E "Fast engine: *[0-9]+" "$LOG" | tail -1)
[ -n "$STATS" ] || fail "'tntopt stats' çıktısı log'da yok"
FAST=$(echo "$STATS" | sed -E 's/.*Fast engine: *([0-9]+).*/\1/')
GROUPED=$(echo "$STATS" | sed -E 's/.*Grouped: *([0-9]+).*/\1/')
[ $((FAST + GROUPED)) -gt 0 ] || fail "patlama sayaçları 0 (TNT işlenmedi): $STATS"
sum "✅ Paper $MC duman testi geçti — $STATS"

# 6) Bench tablosu + gerileme eşiği (RAY_CACHE okuma azalması >= BENCH_MIN_RATIO, varsayılan 2.0)
BR=$(grep -E "BENCH_RESULT" "$LOG" | tail -1)
[ -n "$BR" ] || fail "konsol bench çıktısı (BENCH_RESULT) yok"
g() { echo "$BR" | sed -E "s/.*[ ]$1=([0-9.]+).*/\1/"; }
VR=$(g vanilla_reads); FR=$(g fast_reads); WR=$(g wave_reads)
VU=$(g vanilla_us); FU=$(g fast_us); WU=$(g wave_us)
VB=$(g vanilla_blocks); FB=$(g fast_blocks); WB=$(g wave_blocks)
RATIO=$(awk -v a="$VR" -v b="$FR" 'BEGIN{printf "%.2f", a/(b>0?b:1)}')
WRATIO=$(awk -v a="$VR" -v b="$WR" 'BEGIN{printf "%.2f", a/(b>0?b:1)}')
sum ""
sum "| Algoritma | µs/patlama | Dünya okuma | Krater (blok) | Okuma azalması |"
sum "|---|---|---|---|---|"
sum "| vanilla | $VU | $VR | $VB | 1.00× |"
sum "| RAY_CACHE | $FU | $FR | $FB | ${RATIO}× |"
sum "| WAVEFRONT | $WU | $WR | $WB | ${WRATIO}× |"
MIN="${BENCH_MIN_RATIO:-2.0}"
awk -v r="$RATIO" -v m="$MIN" 'BEGIN{exit !(r>=m)}' || fail "bench gerilemesi: RAY_CACHE okuma azalması ${RATIO}× < ${MIN}×"
[ "$VB" = "$FB" ] || fail "RAY_CACHE krateri vanilla'dan farklı ($FB != $VB blok)"
sum "✅ Bench geçti (RAY_CACHE ${RATIO}× ≥ ${MIN}×, krater birebir)"
