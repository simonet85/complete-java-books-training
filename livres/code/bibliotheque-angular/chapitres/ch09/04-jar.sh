arreter_api
demarrer_jar
echo "Le jar répond ; santé : $(curl -s "$API/actuator/health/readiness" | python -c 'import sys,json; print(json.load(sys.stdin)["status"])')"
