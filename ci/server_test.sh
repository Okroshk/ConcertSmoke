#!/usr/bin/env bash
# Installs a clean Forge server, adds the built jar and exercises the block.
set -euo pipefail
FORGE=1.16.5-36.2.34
ROOT=$PWD
mkdir -p server/mods && cd server
curl -fsSL -o installer.jar "https://maven.minecraftforge.net/net/minecraftforge/forge/$FORGE/forge-$FORGE-installer.jar"
java -jar installer.jar --installServer > installer.log 2>&1
cp "$ROOT/build/libs/ConcertSmoke-forge-1.16.5-1.1.1.jar" mods/
echo "eula=true" > eula.txt
printf 'online-mode=false\nlevel-type=flat\n' > server.properties
: > commands
tail -f commands | java -Xmx2G -jar "forge-$FORGE.jar" nogui > "$ROOT/server.log" 2>&1 &
wait_for() { for _ in $(seq 1 300); do grep -qE "$1" "$ROOT/server.log" && return 0; sleep 1; done; echo "TIMEOUT: $1"; return 1; }
run() { echo "$1" >> commands; sleep "${2:-2}"; }
wait_for 'Done \('
run "forceload add 0 0" 5
run "setblock 0 100 0 concertsmoke:smoke_machine"
run "data merge block 0 100 0 {Running:1b,Duration:3,Remaining:60,Mode:1}" 10
run "data get block 0 100 0"
run "loot spawn 0 102 0 mine 0 100 0 minecraft:iron_pickaxe"
run "data merge block 0 100 0 {Duration:0}"
run "setblock 1 100 0 minecraft:redstone_block"
run "data get block 0 100 0"
run "setblock 1 100 0 minecraft:air"
run "data get block 0 100 0"
run "setblock 5 100 0 concertsmoke:laser_projector[facing=east]"
run "setblock 6 100 0 minecraft:redstone_block"
run "data get block 5 100 0"
run "setblock 6 100 0 minecraft:air"
run "data get block 5 100 0"
run "loot spawn 5 102 0 mine 5 100 0 minecraft:iron_pickaxe"
run "stop" 20
wait_for 'concertsmoke:smoke_machine'
STATES=$(grep 'has the following block data' "$ROOT/server.log" | grep -oE 'Running: [01]b' | grep -oE '[01]b' | tr '\n' ' ')
echo "running states: $STATES"
# timer stop, smoke redstone on/off, laser redstone on/off
[ "$STATES" = "0b 1b 0b 1b 0b " ] || { echo "unexpected states"; exit 1; }
grep -E 'Dropped 1 \[Laser Projector\]' "$ROOT/server.log"
grep -E 'Dropped 1 ' "$ROOT/server.log" || { echo "block did not drop itself"; exit 1; }
if grep -iE '(error|exception).*concertsmoke|concertsmoke.*(error|exception)|Parsing error|Couldn.t parse' "$ROOT/server.log"; then exit 1; fi
echo "SERVER TEST PASSED"
