#!/usr/bin/env bash
# Arranca un servidor de desarrollo, espera a "Done", manda comandos por consola y lo para.
# Uso: pruebas/consola.sh <carpeta_version> <tarea_gradle> <log> "<comando1>" "<comando2>" ...
set -u
DIR=$1; TASK=$2; LOG=$3; shift 3
cd "$DIR"
mkdir -p "$(dirname "$LOG")"; : > "$LOG"
pausa() { timeout "$1" tail -f /dev/null 2>/dev/null; }
{
  for _ in $(seq 1 240); do grep -q 'Done (' "$LOG" && break; pausa 2; done
  for cmd in "$@"; do echo "$cmd"; pausa 3; done
  echo stop
  pausa 30
} | ./gradlew "$TASK" --console=plain > "$LOG" 2>&1
