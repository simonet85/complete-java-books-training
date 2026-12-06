mkdir -p atelier # @cache
curl -s -w "\nHTTP %{http_code}\n" -X POST localhost:8080/membres -H "Content-Type: application/json" \
     -d '{"nom": "Awa Koné", "email": "awa@exemple.fr"}'
journal "JSON parse error" | grep -o "JSON parse error.*"
printf '%s' '{"nom": "Awa Koné", "email": "awa@exemple.fr"}' > atelier/awa.json
curl -s -w "\nHTTP %{http_code}\n" -X POST localhost:8080/membres -H "Content-Type: application/json" \
     --data-binary @atelier/awa.json
arreter
