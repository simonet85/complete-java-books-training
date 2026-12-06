cp ../ressources/ReservationTest.java src/test/java/fr/exemple/bibliotheque/
git add --all && git commit -q -m "Test des réservations"
mvn -q test 2>&1 | grep "ERROR.*ReservationTest" | head -4
exit 1   # @cache
