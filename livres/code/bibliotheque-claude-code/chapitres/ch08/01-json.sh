claude -p "Combien de classes compte src/main ? Réponds par un nombre seulement." --output-format json > reponse.json
python -c "
import json
r = json.load(open('reponse.json'))
print('réponse :', r['result'])
print('tours :', r['num_turns'], '; durée :', r['duration_ms'], 'ms ; coût indicatif :', round(r['total_cost_usd'], 3), '\$')
"
rm reponse.json   # @cache
