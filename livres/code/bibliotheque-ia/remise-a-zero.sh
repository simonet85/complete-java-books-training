# Repart de zéro : plus d'assistant lancé, plus de fichiers de travail.
curl -s -X POST localhost:8080/actuator/shutdown > /dev/null 2>&1 || true
sleep 3
rm -f assistant.log requete.json outils-vus.txt
true
