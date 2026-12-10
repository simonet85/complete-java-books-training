titre "Construction complète sans tests"
mvn -B -DskipTests clean package 2>&1 \
    | grep -E "^\[INFO\] Building |BUILD SUCCESS|Total time"

titre "Jars produits"
find . -path "*/target/*.jar" -not -path "./consommateur/*" -not -path "./build/*" \
    | sort | while read -r jar; do
        printf '%8d  %s\n' "$(wc -c < "$jar")" "$jar"
    done
