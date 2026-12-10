cd exemples/avant
set +e
flutter test
code=$?
set -e
echo
echo "code de sortie : $code"
