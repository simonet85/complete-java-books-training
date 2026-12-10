mvnq compile spotbugs:check
python qualite/resume.py spotbugs target/spotbugsXml.xml --seulement propre --max 0
echo "spotbugs:check passe : aucun bug dans le code propre"
