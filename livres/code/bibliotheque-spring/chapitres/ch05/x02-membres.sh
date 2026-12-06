curl -s -w "\nHTTP %{http_code}\n" -X POST localhost:8080/membres -H "Content-Type: application/json" \
     -d '{"nom": "Fatou Diallo", "email": "fatou@exemple.fr"}'
curl -s -w "\nHTTP %{http_code}\n" localhost:8080/membres/99
arreter
