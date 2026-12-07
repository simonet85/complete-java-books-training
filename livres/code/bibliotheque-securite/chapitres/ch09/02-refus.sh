echo "sans jeton                     : $(curl -s -o /dev/null -w '%{http_code}' localhost:8090/livres)"
echo "Awa supprime un livre          : $(curl -s -o /dev/null -w '%{http_code}' -X DELETE -H "Authorization: Bearer $(jeton awa)" localhost:8090/livres/9782070360024)"
echo "Awa lit les pénalités de Koffi : $(curl -s -o /dev/null -w '%{http_code}' -H "Authorization: Bearer $(jeton awa)" localhost:8090/emprunts/penalites/2)"
echo "Koffi liste les retards        : $(curl -s -o /dev/null -w '%{http_code}' -H "Authorization: Bearer $(jeton koffi)" localhost:8090/emprunts/en-retard)"
