#!/usr/bin/env bash
set -euo pipefail

# Ejecutar desde cualquier directorio, con Git Bash o Bash.
cd -- "$(dirname -- "${BASH_SOURCE[0]}")"

if [[ ! -f componente/pom.xml || ! -f consumidor/pom.xml ]]; then
    echo "Error: coloca este script junto a las carpetas componente y consumidor." >&2
    exit 1
fi

if ! command -v mvn >/dev/null 2>&1; then
    echo "Error: Maven (mvn) no esta disponible en el PATH." >&2
    exit 1
fi

echo "=== MODELO: Jugueteria ==="
echo "1. Compilando e instalando el componente en Maven local..."
(cd componente && mvn clean install)

echo "2. Compilando y ejecutando el consumidor..."
(cd consumidor && mvn clean compile exec:java)
