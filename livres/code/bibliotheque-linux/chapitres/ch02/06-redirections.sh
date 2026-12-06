grep " 500 " acces.log > erreurs.txt
wc -l < erreurs.txt
date >> erreurs.txt
tail -1 erreurs.txt
ls fichier-absent 2> messages.txt || echo "code de ls : $?"
cat messages.txt
ls fichier-absent 2> /dev/null || echo "(message jeté)"
