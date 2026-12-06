arreter 8081 # @cache
arreter 8080 # @cache
docker compose stop > /dev/null 2>&1 # @cache
(cd notifications && ./mvnw test 2>&1 | grep -E "Tests run:|BUILD")
