titre "Héritage du parent"
printf 'version du projet      : '
mvn -B -q help:evaluate -Dexpression=project.version -DforceStdout
echo
printf 'parent du module       : '
mvn -B -q -pl domaine help:evaluate -Dexpression=project.parent.artifactId -DforceStdout
echo
printf 'release dans le module : '
mvn -B -q -pl domaine help:evaluate -Dexpression=maven.compiler.release -DforceStdout
echo
printf 'encodage dans le module: '
mvn -B -q -pl domaine help:evaluate -Dexpression=project.build.sourceEncoding -DforceStdout
echo
