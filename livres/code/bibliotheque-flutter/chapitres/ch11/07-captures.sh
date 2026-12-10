# Les cinq écrans de l'application native, sur l'émulateur.
ADB=${ADB:-}
if [ -z "$ADB" ]; then
    if command -v adb >/dev/null 2>&1; then ADB=adb; else ADB=/c/dev/android-sdk/platform-tools/adb; fi
fi
SERIAL=$("$ADB" devices | awk 'NR > 1 && $2 == "device" { print $1; exit }')
[ -n "$SERIAL" ] || { echo "aucun émulateur connecté"; exit 1; }
"$ADB" -s "$SERIAL" reverse tcp:8090 tcp:8090
"$ADB" -s "$SERIAL" reverse tcp:8180 tcp:8180

TAILLE=$("$ADB" -s "$SERIAL" shell wm size | sed 's/.*: //')
LARGEUR=${TAILLE%x*}
HAUTEUR=${TAILLE#*x}
X_MILIEU=$((LARGEUR / 2))
X_ALERTES=$((LARGEUR * 83 / 100))
Y_ONGLETS=$((HAUTEUR * 94 / 100))
Y_CANDIDE=$((HAUTEUR * 23 / 100))
Y_GERMINAL=$((HAUTEUR * 29 / 100))

capturer() {
    "$ADB" -s "$SERIAL" exec-out screencap -p > "sorties/ch11/$1"
    echo "capture : sorties/ch11/$1"
}

"$ADB" -s "$SERIAL" install -r build/app/outputs/flutter-apk/app-debug.apk
"$ADB" -s "$SERIAL" shell am force-stop fr.exemple.bibliotheque_flutter
"$ADB" -s "$SERIAL" shell am start -n fr.exemple.bibliotheque_flutter/.MainActivity
sleep 8
capturer 07-catalogue.png

"$ADB" -s "$SERIAL" shell input tap "$X_MILIEU" "$Y_GERMINAL"
sleep 3
capturer 08-fiche-germinal.png

"$ADB" -s "$SERIAL" shell input keyevent 4
sleep 1
"$ADB" -s "$SERIAL" shell input tap "$X_MILIEU" "$Y_CANDIDE"
sleep 3
capturer 09-fiche-candide.png

"$ADB" -s "$SERIAL" shell input keyevent 4
sleep 1
"$ADB" -s "$SERIAL" shell input tap "$X_MILIEU" "$Y_ONGLETS"
sleep 3
capturer 10-emprunts.png

"$ADB" -s "$SERIAL" shell input tap "$X_ALERTES" "$Y_ONGLETS"
sleep 3
capturer 11-alertes.png
