demarrer_mock
echo "json-server répond sur le port de l'API :"
curl -s "$API/livres" | python -c "import sys,json; print(json.dumps(json.load(sys.stdin), indent=2, ensure_ascii=False))"
