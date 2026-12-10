mvnq clean test jacoco:report
echo "Version historique, fichiers sous 85 % de lignes :"
python qualite/resume.py jacoco target/site/jacoco/jacoco.xml --seulement avant --min 85
echo
echo "Version propre, fichiers sous 85 % de lignes :"
python qualite/resume.py jacoco target/site/jacoco/jacoco.xml --seulement propre --min 85
