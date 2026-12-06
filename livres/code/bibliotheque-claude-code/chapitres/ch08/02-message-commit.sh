sed -i "s/EMPRUNTS_MAXIMUM = 3/EMPRUNTS_MAXIMUM = 5/" src/main/java/fr/exemple/bibliotheque/Bibliotheque.java
git diff | claude -p "Écris le message de commit de ce changement, en français : une ligne de 60 caractères au plus, une ligne vide, puis une phrase d'explication. Rien d'autre." --output-format text > message.txt
cat message.txt
git checkout -- .   # @cache
rm message.txt   # @cache
