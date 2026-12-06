curl -s https://api.anthropic.com/v1/models -H "x-api-key: $ANTHROPIC_API_KEY" -H "anthropic-version: 2023-06-01" \
  | python -c "import json, sys; [print(m['id']) for m in json.load(sys.stdin)['data']]" | head -8
