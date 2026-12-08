set +e
mvnq clean test -Dtest=ProprieteFausse >/dev/null 2>&1
code=$?
set -e
python rapport.py
if [ "$code" -eq 0 ]; then
    echo "la propriété aurait dû être réfutée"
    exit 1
fi
exit 0
