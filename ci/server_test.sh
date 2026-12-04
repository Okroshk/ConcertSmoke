#!/usr/bin/env bash
# Installs a clean NeoForge server, adds the built jar and exercises the block.
set -euo pipefail
NEO=21.4.161
ROOT=$PWD
mkdir -p server/mods && cd server
curl -fsSL -o installer.jar "https://maven.neoforged.net/releases/net/neoforged/neoforge/$NEO/neoforge-$NEO-installer.jar"
java -jar installer.jar --installServer > installer.log 2>&1
cp "$ROOT/build/libs/ConcertSmoke-1.0.0.jar" mods/
echo "eula=true" > eula.txt
printf 'online-mode=false\nlevel-type=minecraft\\:flat\npause-when-empty-seconds=-1\n' > server.properties
: > commands
tail -f commands | bash run.sh nogui > "$ROOT/server.log" 2>&1 &
wait_for() { for _ in $(seq 1 300); do grep -qE "$1" "$ROOT/server.log" && return 0; sleep 1; done; echo "TIMEOUT: $1"; return 1; }
run() { echo "$1" >> commands; sleep "${2:-2}"; }
wait_for 'Done \('
run "forceload add 0 0" 5
run "setblock 0 100 0 concertsmoke:smoke_machine"
run "data merge block 0 100 0 {Running:1b,Duration:3,Remaining:60,Mode:1}" 10
run "data get block 0 100 0"
run "loot spawn 0 102 0 mine 0 100 0 minecraft:iron_pickaxe"
run "stop" 20
wait_for 'concertsmoke:smoke_machine'
grep -E 'has the following block data.*Running: 0b' "$ROOT/server.log" || { echo "timer did not stop the machine"; exit 1; }
grep -E 'Dropped 1 ' "$ROOT/server.log" || { echo "block did not drop itself"; exit 1; }
if grep -iE '(error|exception).*concertsmoke|concertsmoke.*(error|exception)|Parsing error|Couldn.t parse' "$ROOT/server.log"; then exit 1; fi
echo "SERVER TEST PASSED"
