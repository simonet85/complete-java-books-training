BIBLIOTHEQUE_DELAI_EMPRUNT_MS=800 docker compose up -d app
attendre_app   # @cache
curl -s -o /dev/null -w "temps total : %{time_total} s\n" -X POST localhost:8085/emprunts \
    -H "Content-Type: application/json" -d '{"isbn":"9782253096337","idMembre":1}'
