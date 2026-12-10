demarrer_api
servir_web
curl -s -o /dev/null -w 'index : HTTP %{http_code}, %{size_download} octets\n' http://127.0.0.1:8094/
curl -s -o /dev/null -w 'main.dart.js : %{size_download} octets\n' http://127.0.0.1:8094/main.dart.js
curl -s http://127.0.0.1:8093/emprunts/en-retard | python -m json.tool --no-ensure-ascii
python outils/captures.py accueil sorties/ch10/03-accueil.png
arreter_web
arreter_api
