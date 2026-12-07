KOFFI=$(jeton koffi)
echo "POST avec le jeton de koffi (adhérent) :"
curl -s -i -X POST "$API/livres" -H "Authorization: Bearer $KOFFI" -H "Content-Type: application/json" \
     -d '{"isbn": "9782070368228", "titre": "La Peste", "auteur": "Albert Camus", "genre": "roman", "annee": 1947}' \
| grep -E "^HTTP/|^Content-Type"
echo
curl -s -X POST "$API/livres" -H "Authorization: Bearer $KOFFI" -H "Content-Type: application/json" \
     -d '{"isbn": "9782070368228", "titre": "La Peste", "auteur": "Albert Camus", "genre": "roman", "annee": 1947}' \
| python -c "import sys,json; print(json.dumps(json.load(sys.stdin), indent=2, ensure_ascii=False))"
