mvnq clean verify
python qualite/resume.py tests
python qualite/resume.py jacoco target/site/jacoco/jacoco.xml --seulement propre
echo
python qualite/sonar.py mesures bibliotheque-qualite
echo
python qualite/sonar.py defauts bibliotheque-qualite --max 5
