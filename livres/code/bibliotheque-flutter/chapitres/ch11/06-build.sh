# Le build corrigé : l'application demande son jeton à localhost, l'émetteur attendu.
flutter build apk --debug \
    --dart-define=API_BASE_URL=http://127.0.0.1:8090 \
    --dart-define=KEYCLOAK_URL=http://localhost:8180 \
    --dart-define=KEYCLOAK_REALM=bibliotheque \
    --dart-define=KEYCLOAK_CLIENT=bibliotheque-api \
    --dart-define=KEYCLOAK_USER=koffi \
    --dart-define=KEYCLOAK_PASSWORD=koffi \
    --dart-define=ID_MEMBRE=2
ls -l build/app/outputs/flutter-apk/app-debug.apk
