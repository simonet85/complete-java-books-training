titre "Compilation manuelle d'un module isolé"
mkdir -p target/manuel
set +e
javac -d target/manuel $(find application/src/main/java -name '*.java') 2>&1 | head -14
code=${PIPESTATUS[0]}
set -e
echo "code javac = $code"
echo
echo "Sans le classpath des modules amont, la compilation échoue :"
echo "les dépendances ne se devinent pas."
