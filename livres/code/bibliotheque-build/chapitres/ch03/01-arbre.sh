titre "Arbre de dépendances de l'application"
mkdir -p application/target
mvn -B -q -pl application dependency:tree -Dscope=compile \
    -DoutputFile=target/arbre.txt
cat application/target/arbre.txt

titre "Arbre runtime du CLI"
mkdir -p cli/target
mvn -B -q -pl cli dependency:tree -Dscope=runtime \
    -DoutputFile=target/arbre.txt
cat cli/target/arbre.txt
