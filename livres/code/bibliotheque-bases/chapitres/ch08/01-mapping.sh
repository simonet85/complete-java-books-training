echo "== Le mapping declare a l'indexation"
es_q "$ES_URL/livres/_mapping" | joli
echo "== L'analyseur francais en action"
atelier analyser "Les bibliothèques françaises proposent des chevaux"
