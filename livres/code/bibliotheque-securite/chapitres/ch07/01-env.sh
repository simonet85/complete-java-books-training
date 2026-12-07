cp -n .env.example .env
docker compose config | grep -E "KC_BOOTSTRAP_ADMIN_(USERNAME|PASSWORD)" | sed 's/^ *//'
