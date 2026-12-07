echo "Suppression de Bel-Ami :"
capture supprime ch04/03-supprime.png
echo
echo "Livres au catalogue : $(curl -s "$API/livres" | python -c 'import sys,json; print(len(json.load(sys.stdin)))')"
