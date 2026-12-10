titre "Consommateur Maven autonome : aucune version déclarée"
cd consommateur
mvn -B test 2>&1 | grep -E "Building |Running |Tests run:|BUILD SUCCESS"
echo
titre "Arbre résolu par le consommateur"
mvn -B -q dependency:tree -DoutputFile=target/arbre.txt
cat target/arbre.txt
