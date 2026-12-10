java -version 2>&1 | head -1
mvn -v | head -3
docker version --format 'Docker serveur {{.Server.Version}}'
echo
echo "Sources du projet :"
find src -name '*.java' | sort
echo
echo "production : $(find src/main/java -name '*.java' | wc -l) fichiers ;"
echo "tests      : $(find src/test/java -name '*.java' | wc -l) fichiers"
