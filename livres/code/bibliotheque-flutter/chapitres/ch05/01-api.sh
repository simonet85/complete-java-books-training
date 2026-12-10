demarrer_api
echo "recherche « etranger » (sans accent) :"
curl -s 'http://127.0.0.1:8093/livres?titre=etranger' | python -m json.tool --no-ensure-ascii
echo
echo "pénalités du membre 1 :"
curl -s http://127.0.0.1:8093/emprunts/penalites/1 | python -m json.tool --no-ensure-ascii
