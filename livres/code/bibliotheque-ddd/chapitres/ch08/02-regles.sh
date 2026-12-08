grep -n -A3 "@ArchTest" src/test/java/fr/exemple/bibliotheque/ArchitectureTest.java \
    | grep -v "^--$"
