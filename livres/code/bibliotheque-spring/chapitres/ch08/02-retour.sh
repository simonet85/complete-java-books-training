curl -s -w "\n" -X POST localhost:8080/emprunts/1/retour
curl -s -w "\n" localhost:8080/emprunts/penalites/2
curl -s -w "\n" localhost:8080/emprunts/en-retard
curl -s -w "\nHTTP %{http_code}\n" -X POST localhost:8080/emprunts/1/retour
arreter
