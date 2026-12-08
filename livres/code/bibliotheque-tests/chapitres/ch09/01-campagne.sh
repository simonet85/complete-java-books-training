for dossier in chapitres/ch*; do
    nombre=$(find "$dossier" -maxdepth 1 -name '*.sh' | wc -l | tr -d ' ')
    printf '%s : %s script(s)\n' "$(basename "$dossier")" "$nombre"
done
mvnq clean test
python rapport.py --resume
