cd exemples/avant
flutter pub get
set +e
flutter analyze
code=$?
set -e
echo
echo "code de sortie : $code"
