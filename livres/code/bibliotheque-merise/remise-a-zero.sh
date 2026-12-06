#!/bin/bash
# Démarre Oracle s'il est arrêté, attend qu'il réponde, puis recrée l'utilisateur merise, vide.
docker start biblio-oracle > /dev/null
for i in $(seq 1 60); do
    if echo "SELECT 1 FROM dual;" | MSYS_NO_PATHCONV=1 docker exec -i biblio-oracle \
         sqlplus -S -L system/biblio_system@//localhost/XEPDB1 2>/dev/null | grep -q "^[[:space:]]*1$"; then
        break
    fi
    sleep 5
done
MSYS_NO_PATHCONV=1 docker exec -i biblio-oracle sqlplus -S -L system/biblio_system@//localhost/XEPDB1 \
    < sql/utilisateur.sql | grep -E "ORA-" | grep -v "ORA-01918" || true
echo "utilisateur merise recréé"
