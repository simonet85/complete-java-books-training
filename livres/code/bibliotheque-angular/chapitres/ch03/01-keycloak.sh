echo "Démarrage de Keycloak (realm bibliotheque) :"
demarrer_keycloak
echo
echo "Configuration publiée :"
curl -s "$KEYCLOAK/.well-known/openid-configuration" | python -c "import sys,json; d=json.load(sys.stdin); print('émetteur :', d['issuer']); print('jetons   :', d['token_endpoint'])"
