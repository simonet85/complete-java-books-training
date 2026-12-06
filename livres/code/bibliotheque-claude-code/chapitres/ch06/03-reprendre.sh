id=$(claude -p "Combien de règles Bibliotheque.emprunter vérifie-t-elle ? Un nombre seulement." --output-format json | python -c "import json, sys; print(json.load(sys.stdin)['session_id'])")
echo "session : ${id:0:8}..."
claude --resume "$id" -p "Lesquelles ? Une par ligne, sans relire le code."
