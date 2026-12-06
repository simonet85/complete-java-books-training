cd atelier/bibliotheque
sed -i 's/MAX_EMPRUNTS = 3/MAX_EMPRUNTS = 4/' core/src/main/java/bibliotheque/service/ServiceEmprunt.java
git commit -q -am "Emprunts : quatre au lieu de trois"
cd ../..
jenkins_cli build bibliotheque -s -v \
  | grep -E "^\[Pipeline\] \{ \(|Tests run:.*Fail|skipped|Échec|Finished|Completed"
