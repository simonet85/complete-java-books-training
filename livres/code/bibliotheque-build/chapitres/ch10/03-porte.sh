titre "Gradle : deux jars identiques"
mkdir -p sorties/_tmp
gw -q clean :bibliotheque-domaine:jar
cp domaine/build/libs/bibliotheque-domaine-1.0.0.jar sorties/_tmp/g1.jar
gw -q clean :bibliotheque-domaine:jar
cp domaine/build/libs/bibliotheque-domaine-1.0.0.jar sorties/_tmp/g2.jar
sha256sum sorties/_tmp/g1.jar sorties/_tmp/g2.jar
cmp -s sorties/_tmp/g1.jar sorties/_tmp/g2.jar || { echo "jars Gradle différents"; exit 1; }

titre "Maven : deux jars identiques"
mvn -B -q -pl domaine -am clean package
cp domaine/target/bibliotheque-domaine-1.0.0.jar sorties/_tmp/m1.jar
mvn -B -q -pl domaine -am clean package
cp domaine/target/bibliotheque-domaine-1.0.0.jar sorties/_tmp/m2.jar
sha256sum sorties/_tmp/m1.jar sorties/_tmp/m2.jar
cmp -s sorties/_tmp/m1.jar sorties/_tmp/m2.jar || { echo "jars Maven différents"; exit 1; }
rm -rf sorties/_tmp

titre "Publication et consommateurs"
mvn -B -q install -DskipTests
gw -q publish
(cd consommateur && mvn -B -q test)
(cd consommateur-gradle && ../gradlew cleanTest test --no-daemon -q)
echo "Consommateurs Maven et Gradle : tests verts"
echo "Porte finale : builds verts, artefacts reproductibles, consommation vérifiée."
