#!/usr/bin/env bash
# GameTests de Fabric en un servidor de PRODUCCIÓN (Cobblemon para Fabric no arranca en el entorno de desarrollo de Loom).
# Uso: pruebas/fabric_gametest.sh <1.20.1|1.21.1> <serene|fabric|none> <carpeta_trabajo>
# Requiere haber compilado antes: ./gradlew :fabric:remapJar -Pgametest  (en la carpeta de la versión)
set -euo pipefail
MC=$1; SEASONS=$2; WORK=$3
HERE="$(cd "$(dirname "$0")" && pwd)"
ROOT="$HERE/.."
JAVA="${JAVA_HOME:-/c/Program Files/Eclipse Adoptium/jdk-21.0.11.10-hotspot}/bin/java"
LOADER=0.19.3
if [ "$MC" = "1.21.1" ]; then
  DEPS="5SwzqWUu"               # Fabric API 0.116.18+1.21.1
  COBBLEMON="com/cobblemon/fabric/1.8.4+1.21.1/fabric-1.8.4+1.21.1.jar"
  SERENE="q34wStJM sux8kYHe"    # Serene Seasons 10.1.0.9 + GlitchCore 2.1.0.2
  FSEASONS="2mIvRTNp"           # Fabric Seasons 2.4.2-BETA+1.21
  FLK=""                        # Cobblemon 1.8.4 trae fabric-language-kotlin dentro
  GAMETEST_API="2.0.5+6fc22b9919"
else
  DEPS="rvI2dfzR"               # Fabric API 0.92.12+1.20.1
  COBBLEMON="com/cobblemon/fabric/1.5.2+1.20.1/fabric-1.5.2+1.20.1.jar"
  SERENE="GICZwCsE 25HLOiOl"    # Serene Seasons 9.1.0.3 + GlitchCore 0.0.1.1
  FSEASONS="sdV8aBn8"           # Fabric Seasons 2.4.2-BETA+1.20
  FLK="i6MmXDwA"                # fabric-language-kotlin 1.13.6+kotlin.2.2.20 (la 1.14 pide loader 0.19.5)
  GAMETEST_API="1.2.15+1802ada577"
fi
mkdir -p "$WORK"
cd "$WORK"
if [ ! -f fabric-server-launch.jar ]; then
  curl -s -o installer.jar https://maven.fabricmc.net/net/fabricmc/fabric-installer/1.1.0/fabric-installer-1.1.0.jar
  "$JAVA" -jar installer.jar server -mcversion "$MC" -loader "$LOADER" -downloadMinecraft -dir . > install.log 2>&1
fi
rm -rf mods world config/sf_cobblemon_seasons.json
mkdir -p mods
python -I "$HERE/modrinth_dl.py" mods $DEPS $FLK > /dev/null
case "$SEASONS" in
  serene) python -I "$HERE/modrinth_dl.py" mods $SERENE > /dev/null ;;
  fabric) python -I "$HERE/modrinth_dl.py" mods $FSEASONS > /dev/null ;;
esac
[ -f "cobblemon-$MC.jar" ] || curl -s -o "cobblemon-$MC.jar" "https://maven.impactdev.net/repository/development/$COBBLEMON"
cp "cobblemon-$MC.jar" mods/
# El jar de Fabric API publicado no trae el módulo de GameTest (solo va en desarrollo): se añade de la maven de Fabric.
GT="fabric-gametest-api-v1-$GAMETEST_API.jar"
[ -f "$GT" ] || curl -s -o "$GT" "https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-gametest-api-v1/$GAMETEST_API/$GT"
cp "$GT" mods/
cp "$ROOT/$MC/fabric/build/libs/"sf_cobblemon_seasons-fabric-"$MC"-*[0-9].jar mods/
echo "eula=true" > eula.txt
ls mods
"$JAVA" -Xmx3G -Dfabric-api.gametest -Dfabric-api.gametest.report-file="$(pwd -W)/gametest-report.xml" -jar fabric-server-launch.jar nogui > server.log 2>&1 || true
grep -E "GAMETEST|required tests|tests passed|failed|Ni Serene|Estaciones de|Exception" server.log | grep -v "^\s*at " | cut -c1-300 | tail -15
