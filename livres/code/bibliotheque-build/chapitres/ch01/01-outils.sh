titre "Outils disponibles"
java -version 2>&1 | head -1
mvn -v | head -3
gw --version | sed -n '1,8p'
python --version

titre "Fichiers de build du dépôt"
find . -maxdepth 2 \( -name pom.xml -o -name build.gradle -o -name settings.gradle \) \
    -not -path "./build/*" | sort
