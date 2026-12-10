echo "Décisions répétées dans le service d'avant :"
grep -n "switch (\|case ADULTE\|case ETUDIANT\|case SENIOR\|System.out.println(\"Notification" \
    src/main/java/fr/exemple/bibliotheque/patterns/avant/GestionAvant.java
