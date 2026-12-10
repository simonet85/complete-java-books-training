mvnq verify
python qualite/resume.py tests
python qualite/resume.py jacoco target/site/jacoco/jacoco.xml --seulement propre
echo "seuil JaCoCo : 80 % de lignes sur le code propre, tenu"
