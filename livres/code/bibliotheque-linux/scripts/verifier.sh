#!/bin/bash
# Le catalogue répond-il ? Code de retour 0 si oui, 1 sinon (pour cron, ou pour && et ||).
adresse=${1:-http://localhost:8080/sante}
if reponse=$(curl --silent --fail --max-time 3 "$adresse"); then
    echo "$(date '+%F %T') ok : $reponse"
else
    echo "$(date '+%F %T') ÉCHEC : $adresse ne répond pas" >&2
    exit 1
fi
