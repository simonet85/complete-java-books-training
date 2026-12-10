titre "mvn verify : Failsafe ajoute les tests d'intégration"
mvn -B verify 2>&1 \
    | grep -E "Running |Tests run:|BUILD SUCCESS|BUILD FAILURE|surefire:|failsafe:"
echo
titre "Synthèse Surefire + Failsafe"
python outils/resume_tests.py maven
