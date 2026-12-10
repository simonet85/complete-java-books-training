titre "Consommateur Gradle : la plateforme publiée fixe les versions"
cd consommateur-gradle
../gradlew --no-daemon --console=plain -q dependencyInsight \
    --dependency bibliotheque-application --configuration testRuntimeClasspath \
    | sed -n '1,20p'
echo
../gradlew --no-daemon --console=plain -q dependencyInsight \
    --dependency junit-jupiter --configuration testRuntimeClasspath \
    | sed -n '1,22p'
