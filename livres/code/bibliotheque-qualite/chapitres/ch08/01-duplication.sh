mvnq -Pavant clean compile pmd:cpd
echo "== avant : blocs copies-colles =="
python qualite/resume.py cpd target/cpd.xml
echo
mvnq pmd:cpd
echo "== propre : plus aucune copie =="
python qualite/resume.py cpd target/cpd.xml
