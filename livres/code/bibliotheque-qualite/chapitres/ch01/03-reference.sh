mvnq clean test
python qualite/resume.py tests
echo
echo "Couverture de la version propre :"
python qualite/resume.py jacoco target/site/jacoco/jacoco.xml --seulement propre
echo
echo "Couverture de la version historique :"
python qualite/resume.py jacoco target/site/jacoco/jacoco.xml --seulement avant
