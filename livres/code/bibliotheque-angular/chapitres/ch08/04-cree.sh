echo "Le bibliothécaire crée La Peste dans l'interface :"
capture biblio-cree ch08/04-cree.png
echo
echo "Vérification par l'API :"
curl -s "$API/livres/9782070368228" -H "Authorization: Bearer $(jeton bibliothecaire)" | python -c "import sys,json; d=json.load(sys.stdin); print(d['titre'], '-', d['auteur'])"
