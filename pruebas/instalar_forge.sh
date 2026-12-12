#!/usr/bin/env bash
# Instala un servidor real de NeoForge 1.21.1 o Forge 1.20.1 con Cobblemon (+ Serene Seasons opcional) para probar jars finales.
# Uso: pruebas/instalar_forge.sh <1.20.1|1.21.1> <serene|none> <carpeta>
set -euo pipefail
MC=$1; SEASONS=$2; WORK=$3
HERE="$(cd "$(dirname "$0")" && pwd)"
JAVA="${JAVA_HOME:-/c/Program Files/Eclipse Adoptium/jdk-21.0.11.10-hotspot}/bin/java"
if [ "$MC" = "1.21.1" ]; then
  INSTALLER="https://maven.neoforged.net/releases/net/neoforged/neoforge/21.1.268/neoforge-21.1.268-installer.jar"
  ARGS="libraries/net/neoforged/neoforge/21.1.268/win_args.txt"
  COBBLEMON="com/cobblemon/neoforge/1.8.4+1.21.1/neoforge-1.8.4+1.21.1.jar"
  KFF="9ZlVvei8"; SERENE="pHEgQQUE S2TfWrZR"
else
  INSTALLER="https://maven.minecraftforge.net/net/minecraftforge/forge/1.20.1-47.4.29/forge-1.20.1-47.4.29-installer.jar"
  ARGS="libraries/net/minecraftforge/forge/1.20.1-47.4.29/win_args.txt"
  COBBLEMON="com/cobblemon/forge/1.5.2+1.20.1/forge-1.5.2+1.20.1.jar"
  KFF="Zsh14XeQ"; SERENE="WMrhrybF pYPZ5MNI"
fi
mkdir -p "$WORK"; cd "$WORK"
if [ ! -f "$ARGS" ]; then
  curl -s -o installer.jar "$INSTALLER"
  "$JAVA" -jar installer.jar --installServer > install.log 2>&1
fi
rm -rf mods world; mkdir -p mods
python -I "$HERE/modrinth_dl.py" mods $KFF > /dev/null
[ "$SEASONS" = "serene" ] && python -I "$HERE/modrinth_dl.py" mods $SERENE > /dev/null
[ -f "cobblemon-$MC.jar" ] || curl -s -o "cobblemon-$MC.jar" "https://maven.impactdev.net/repository/development/$COBBLEMON"
cp "cobblemon-$MC.jar" mods/
echo "eula=true" > eula.txt
printf "online-mode=false\nserver-port=25604\n" > server.properties
echo "$ARGS"
