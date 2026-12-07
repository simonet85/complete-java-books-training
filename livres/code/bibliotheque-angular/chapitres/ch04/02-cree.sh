echo "Création de Bel-Ami :"
capture ajouter-cree ch04/02-cree.png
echo
echo "Vérification du côté de json-server :"
curl -s "$API/livres?isbn=9782253006503" | python -c "import sys,json; print(json.load(sys.stdin)[0]['titre'])"
