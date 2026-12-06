demarrer --bibliotheque.aujourdhui=2026-12-01
curl -s -o /dev/null -X POST localhost:8080/membres -H "Content-Type: application/json" \
     -d '{"nom": "Fatou Diallo", "email": "fatou@exemple.fr"}'
for isbn in 9782070408504 9782070408504 9782070360024 9782253096337 9782253009689; do
  curl -s -o /dev/null -w "$isbn : %{http_code}\n" -X POST localhost:8080/emprunts \
       -H "Content-Type: application/json" -d "{\"isbn\": \"$isbn\", \"idMembre\": 3}"
done
curl -s -w "\n" -X POST localhost:8080/emprunts -H "Content-Type: application/json" \
     -d '{"isbn": "9782253009689", "idMembre": 3}'
arreter
