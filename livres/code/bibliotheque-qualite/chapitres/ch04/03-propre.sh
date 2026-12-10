mvnq pmd:check
mvnq pmd:cpd
python qualite/resume.py cpd target/cpd.xml
echo "pmd:check passe : aucune violation dans le code propre"
