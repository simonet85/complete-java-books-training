cd atelier/bibliotheque
sed -i 's/MAX_EMPRUNTS = 3/MAX_EMPRUNTS = 4/' core/src/main/java/bibliotheque/service/ServiceEmprunt.java
git commit -q -am "Emprunts : quatre au lieu de trois"
cd ../..
gitlab_local tester | grep -E "Tests run:|FAILURE|unMembre|BUILD|PASS|FAIL"
