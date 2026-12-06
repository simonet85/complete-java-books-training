tail -n +2 livres.csv | cut -d";" -f2,3 | sort -t";" -k2
