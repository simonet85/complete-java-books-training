titre "Maven : artefact consommé depuis le dépôt local"
ls "$HOME/.m2/repository/fr/exemple/bibliotheque/bibliotheque-application/1.0.0/"
cd consommateur
mvn -B -q dependency:tree -DoutputFile=target/arbre.txt
cat target/arbre.txt
cd ..

titre "Gradle : artefact consommé depuis build/repo-gradle"
ls build/repo-gradle/fr/exemple/bibliotheque/bibliotheque-application/1.0.0/ | head -6
cd consommateur-gradle
../gradlew --no-daemon --console=plain dependencyInsight \
    --dependency bibliotheque-application --configuration testRuntimeClasspath
