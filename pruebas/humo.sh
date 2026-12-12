#!/usr/bin/env bash
# Prueba de humo de un jar final en un servidor real ya instalado: arranca, espera a "Done", manda comandos y para.
# Uso: pruebas/humo.sh <carpeta_servidor> "<comando java de arranque>" "<comando1>" ...
set -u
DIR=$1; START=$2; shift 2
cd "$DIR"
: > humo.log
pausa() { timeout "$1" tail -f /dev/null 2>/dev/null; }
{
  for _ in $(seq 1 150); do grep -q 'Done (' humo.log && break; grep -q 'Exception in server tick loop\|Crash report saved\|Failed to start' humo.log && break; pausa 2; done
  for cmd in "$@"; do echo "$cmd"; pausa 3; done
  echo stop
  pausa 20
} | eval "$START" > humo.log 2>&1
grep -E "Done \(|Influencia|Estaciones de|Ni Serene|Season:|Types:|Exception|Crash|Stopping the" humo.log | grep -v "^\s*at " | cut -c1-200
