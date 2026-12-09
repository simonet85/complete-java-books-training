echo "== Deux URL signees"
atelier presigner > target/presigner.txt
cat target/presigner.txt
echo "== La longue URL, tout de suite"
URL_LONGUE=$(sed -n 's/^URL 60 s : //p' target/presigner.txt)
curl -s -o target/objet-signe.json -w 'HTTP %{http_code}, %{size_download} octets\n' "$URL_LONGUE"
python -c "import json; d=json.load(open('target/objet-signe.json', encoding='utf-8')); print(d['isbn'], d['titre'])"
echo "== La courte URL, tout de suite"
URL_COURTE=$(sed -n 's/^URL 5 s  : //p' target/presigner.txt)
curl -s -o /dev/null -w 'HTTP %{http_code}\n' "$URL_COURTE"
echo "== La meme URL, apres sept secondes"
attendre 7
curl -s -o /dev/null -w 'HTTP %{http_code}\n' "$URL_COURTE"
