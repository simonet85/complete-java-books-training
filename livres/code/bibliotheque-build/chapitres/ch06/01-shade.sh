titre "Construction du jar exécutable"
mvn -B -q -pl cli -am clean package -DskipTests
ls -l cli/target/*.jar

titre "Jar ombragé (artefact principal)"
python outils/entree_jar.py cli/target/bibliotheque-cli-1.0.0.jar

titre "Jar d'origine conservé par le plugin"
python outils/entree_jar.py cli/target/original-bibliotheque-cli-1.0.0.jar
