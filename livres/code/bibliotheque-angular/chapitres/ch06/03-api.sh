demarrer
echo "Journal de démarrage :"
journal 'Tomcat started'
echo
echo "Santé de l'API : $(curl -s "$API/actuator/health/readiness" | python -c 'import sys,json; print(json.load(sys.stdin)["status"])')"
