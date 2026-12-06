#!/bin/bash
# Depuis le poste : envoie une version du catalogue sur le serveur, l'active, et vérifie.
# Usage : ./deployer.sh VERSION
set -euo pipefail

version=$1
serveur=serveur
jar=catalogue-$version.jar

echo "1. envoi de $jar"
scp -q "$jar" "$serveur:/tmp/$jar"
echo "2. installation et redémarrage"
ssh "$serveur" "sudo install -o root -g root -m 644 /tmp/$jar /opt/catalogue/$jar \
    && sudo ln -sfn /opt/catalogue/$jar /opt/catalogue/catalogue.jar \
    && sudo systemctl restart catalogue && rm /tmp/$jar"
echo "3. vérification"
for essai in 1 2 3 4 5 6 7 8 9 10; do
    if reponse=$(curl --silent --fail "http://$serveur:8080/sante"); then
        echo "   le serveur répond : $reponse"
        exit 0
    fi
    sleep 1
done
echo "   le serveur ne répond pas : voir sudo journalctl -u catalogue" >&2
exit 1
