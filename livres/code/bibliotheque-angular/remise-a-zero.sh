#!/usr/bin/env bash
# Remet l'atelier à zéro : arrête les serveurs du tome et les conteneurs du projet api.
# Ne touche qu'aux programmes reconnus comme ceux du tome (port + ligne de commande).
cd "$(dirname "$0")" || exit 1
source ./outils.sh

arreter_web
arreter_mock
arreter_api

( cd api && docker compose down ) > /dev/null 2>&1 || true

rm -rf atelier
mkdir -p atelier
