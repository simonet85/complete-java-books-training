demo facade
echo
echo "La façade et son point d'entrée :"
grep -n "public BibliothequeFacade\|public Emprunt emprunter\|public Emprunt rendre\|public void annulerDerniere" \
    src/main/java/fr/exemple/bibliotheque/patterns/facade/BibliothequeFacade.java
