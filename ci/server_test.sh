#!/usr/bin/env bash
# Installs a clean Forge server, adds the built jar and exercises the block.
set -euo pipefail
FORGE=1.16.5-36.2.39
ROOT=$PWD
mkdir -p server/mods && cd server
curl -fsSL -o installer.jar "https://maven.minecraftforge.net/net/minecraftforge/forge/$FORGE/forge-$FORGE-installer.jar"
java -jar installer.jar --installServer > installer.log 2>&1
cp "$ROOT/build/libs/ConcertDisplay.jar" mods/
echo "eula=true" > eula.txt
printf 'online-mode=false\nlevel-type=flat\n' > server.properties
: > commands
tail -f commands | java -Dfile.encoding=UTF-8 -Xmx2G -jar "forge-$FORGE.jar" nogui > "$ROOT/server.log" 2>&1 &
wait_for() { for _ in $(seq 1 300); do grep -qE "$1" "$ROOT/server.log" && return 0; sleep 1; done; echo "TIMEOUT: $1"; return 1; }
run() { echo "$1" >> commands; sleep "${2:-2}"; }
wait_for 'Done \('
run "forceload add 0 0" 5
run "setblock 0 100 0 concertdisplay:led_screen[facing=south]"
run "setblock 1 100 0 concertdisplay:led_screen[facing=south]"
run "data merge block 0 100 0 {Text:\"ПРИВЕТ MISKIDHH\",Font:1,Color:65280}"
run "data get block 0 100 0"
run "loot spawn 0 102 0 mine 0 100 0 minecraft:iron_pickaxe"
run "stop" 20
grep -E 'has the following block data.*ПРИВЕТ MISKIDHH' "$ROOT/server.log" || { echo "text was not stored"; exit 1; }
grep -E 'Dropped 1 ' "$ROOT/server.log" || { echo "block did not drop itself"; exit 1; }
if grep -iE '(error|exception).*concertdisplay|concertdisplay.*(error|exception)|Parsing error|Couldn.t parse' "$ROOT/server.log"; then exit 1; fi
echo "SERVER TEST PASSED"
