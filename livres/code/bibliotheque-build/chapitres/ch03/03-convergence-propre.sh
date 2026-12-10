titre "Projet : convergence imposée par la règle du parent"
mvn -B validate 2>&1 | grep -E "^\[INFO\] Building |BUILD SUCCESS"

titre "Versions retenues pour l'application"
mkdir -p application/target
mvn -B -q -pl application dependency:tree -Dscope=compile \
    -DoutputFile=target/arbre.txt
cat application/target/arbre.txt
