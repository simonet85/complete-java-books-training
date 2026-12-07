demarrer_oracle
demarrer_keycloak
echo "Oracle et Keycloak sont prêts :"
docker inspect --format '{{.State.Health.Status}}' api-oracle-1
curl -s "$KEYCLOAK/.well-known/openid-configuration" |
    python -c "import sys,json; print('realm exposé :', json.load(sys.stdin)['issuer'])"
