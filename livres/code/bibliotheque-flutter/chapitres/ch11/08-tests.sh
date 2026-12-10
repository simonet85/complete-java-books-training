# La porte côté serveur : les tests de l'API sécurisée (Maven, Testcontainers).
cd ../bibliotheque-securite
./mvnw test > target/ch11-mvn.log 2>&1
grep -E "^\[INFO\] Tests run:" target/ch11-mvn.log | tail -n 1
grep -E "BUILD (SUCCESS|FAILURE)" target/ch11-mvn.log
