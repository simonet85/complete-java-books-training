set -e -o pipefail
if ! mvn -q test > target/tests.log 2>&1; then
  tail -40 target/tests.log
  exit 1
fi
grep -h "Tests run" target/surefire-reports/*.txt | sed 's/^/  /'
awk '/Tests run:/ {t += $3; f += $5; e += $7; s += $9}
     END {printf "total : %d tests, %d échec(s), %d erreur(s), %d ignoré(s)\n", t, f, e, s}' \
  target/surefire-reports/*.txt
