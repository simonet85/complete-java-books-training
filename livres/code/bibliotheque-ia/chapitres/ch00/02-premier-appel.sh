cat > requete.json <<'FIN'
{
  "model": "claude-opus-5-5",
  "max_tokens": 300,
  "messages": [ { "role": "user", "content": "Dis bonjour aux lecteurs d'un livre sur Java, en une phrase." } ]
}
FIN
curl -s https://api.anthropic.com/v1/messages \
     -H "x-api-key: $ANTHROPIC_API_KEY" -H "anthropic-version: 2023-06-01" \
     -H "content-type: application/json" --data-binary @requete.json \
  | python -m json.tool --no-ensure-ascii
