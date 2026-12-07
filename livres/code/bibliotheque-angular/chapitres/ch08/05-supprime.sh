echo "Puis il supprime La Peste :"
capture supprime-api ch08/05-supprime.png
echo
echo "Livres au catalogue : $(curl -s "$API/livres" -H "Authorization: Bearer $(jeton bibliothecaire)" | python -c 'import sys,json; print(len(json.load(sys.stdin)))')"
