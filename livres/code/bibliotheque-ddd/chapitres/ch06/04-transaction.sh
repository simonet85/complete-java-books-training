echo "Verrou pessimiste sur la ligne du livre :"
grep -n -B2 -A2 "FOR UPDATE" \
    src/main/java/fr/exemple/bibliotheque/adaptateurs/jdbc/DepotLivresJdbc.java
echo
echo "Frontière transactionnelle :"
grep -n "setAutoCommit\|commit()\|rollback()" \
    src/main/java/fr/exemple/bibliotheque/adaptateurs/jdbc/UniteDeTravailJdbc.java
