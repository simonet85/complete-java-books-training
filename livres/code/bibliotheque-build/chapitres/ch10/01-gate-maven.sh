titre "Porte Maven : clean verify"
mvn -B clean verify 2>&1 \
    | grep -E "^\[INFO\] Building |Tests run:|BUILD SUCCESS|BUILD FAILURE|SUCCESS \[|FAILURE \["
echo
titre "Tests exécutés"
python outils/resume_tests.py maven
echo
titre "Couverture"
python outils/resume_jacoco.py
