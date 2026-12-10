# Le piège, reproduit : un jeton émis par 127.0.0.1 est refusé par l'API.
ADB=${ADB:-}
if [ -z "$ADB" ]; then
    if command -v adb >/dev/null 2>&1; then ADB=adb; else ADB=/c/dev/android-sdk/platform-tools/adb; fi
fi
SERIAL=$("$ADB" devices | awk 'NR > 1 && $2 == "device" { print $1; exit }')
[ -n "$SERIAL" ] || { echo "aucun émulateur connecté"; exit 1; }
"$ADB" -s "$SERIAL" reverse tcp:8090 tcp:8090
"$ADB" -s "$SERIAL" reverse tcp:8180 tcp:8180

flutter build apk --debug \
    --dart-define=API_BASE_URL=http://127.0.0.1:8090 \
    --dart-define=KEYCLOAK_URL=http://127.0.0.1:8180 \
    --dart-define=KEYCLOAK_REALM=bibliotheque \
    --dart-define=KEYCLOAK_CLIENT=bibliotheque-api \
    --dart-define=KEYCLOAK_USER=koffi \
    --dart-define=KEYCLOAK_PASSWORD=koffi \
    --dart-define=ID_MEMBRE=2

"$ADB" -s "$SERIAL" install -r build/app/outputs/flutter-apk/app-debug.apk
"$ADB" -s "$SERIAL" shell am force-stop fr.exemple.bibliotheque_flutter
"$ADB" -s "$SERIAL" shell am start -n fr.exemple.bibliotheque_flutter/.MainActivity
sleep 8
"$ADB" -s "$SERIAL" exec-out screencap -p > sorties/ch11/05-erreur-401.png
echo "capture : sorties/ch11/05-erreur-401.png"
