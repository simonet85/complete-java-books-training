#!/bin/bash
# À lancer une fois, avec sudo, sur le serveur : l'utilisateur, les dossiers, les services.
set -euo pipefail
ici=$(dirname "$0")

useradd --system --no-create-home --shell /usr/sbin/nologin catalogue
install -d -o root -g root -m 755 /opt/catalogue /etc/catalogue
install -d -o catalogue -g catalogue -m 750 /var/lib/catalogue
install -o root -g catalogue -m 640 "$ici/catalogue.env" /etc/catalogue/catalogue.env
install -o catalogue -g catalogue -m 640 "$ici/../livres.csv" /var/lib/catalogue/livres.csv
install -m 755 "$ici/../scripts/sauvegarde.sh" /usr/local/bin/sauvegarde.sh
install -m 644 "$ici"/catalogue.service "$ici"/sauvegarde-catalogue.* /etc/systemd/system/
systemctl daemon-reload
systemctl enable catalogue.service sauvegarde-catalogue.timer
systemctl start sauvegarde-catalogue.timer
echo "serveur prêt"
