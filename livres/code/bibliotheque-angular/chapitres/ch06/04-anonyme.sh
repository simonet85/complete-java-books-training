echo "Sans jeton :"
curl -s -i "$API/livres" | grep -E "^HTTP/|^WWW-Authenticate|^Content-Type"
echo
curl -s "$API/livres" | python -c "import sys,json; print(json.dumps(json.load(sys.stdin), indent=2, ensure_ascii=False))"
