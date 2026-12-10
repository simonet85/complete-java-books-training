titre "mvn clean test : uniquement les tests unitaires"
mvn -B clean test 2>&1 | grep -E "Running |Tests run:|BUILD SUCCESS|BUILD FAILURE"
echo
titre "Synthèse des rapports Surefire"
python outils/resume_tests.py maven
