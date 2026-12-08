for q in 'sum(bibliotheque_livres)' \
         'sum(rate(bibliotheque_emprunts_total[5m]))' \
         'histogram_quantile(0.95, sum by (le) (rate(http_server_requests_seconds_bucket[5m])))'; do
    echo "requête : $q"
    curl -sG localhost:9090/api/v1/query --data-urlencode "query=$q" | python -c '
import sys, json
resultats = json.load(sys.stdin)["data"]["result"]
print("  ", resultats[0]["value"][1] if resultats else "aucun résultat")
'
done
