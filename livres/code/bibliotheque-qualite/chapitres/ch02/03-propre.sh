mvnq checkstyle:checkstyle@verification
python qualite/resume.py checkstyle target/checkstyle-result.xml --max 0
mvnq checkstyle:check@verification
echo "checkstyle:check passe : aucune violation dans le code propre"
