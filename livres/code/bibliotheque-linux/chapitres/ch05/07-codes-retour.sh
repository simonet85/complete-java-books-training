grep -q Hugo livres.csv
echo "grep a trouvé : code $?"
grep -q Zola livres.csv || echo "grep n a rien trouvé : code $?"
ls fichier-absent 2>/dev/null || echo "ls a échoué : code $?"
grep -q Verne livres.csv && echo "Verne est au catalogue"
