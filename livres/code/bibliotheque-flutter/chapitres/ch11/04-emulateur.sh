# L'émulateur Android présent, et les deux tunnels adb reverse.
ADB=${ADB:-}
if [ -z "$ADB" ]; then
    if command -v adb >/dev/null 2>&1; then ADB=adb; else ADB=/c/dev/android-sdk/platform-tools/adb; fi
fi
SERIAL=$("$ADB" devices | awk 'NR > 1 && $2 == "device" { print $1; exit }')
[ -n "$SERIAL" ] || { echo "aucun émulateur connecté"; exit 1; }

"$ADB" devices -l
"$ADB" -s "$SERIAL" reverse tcp:8090 tcp:8090
"$ADB" -s "$SERIAL" reverse tcp:8180 tcp:8180
"$ADB" -s "$SERIAL" reverse --list
flutter devices
