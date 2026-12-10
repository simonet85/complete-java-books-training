verifier
echo
echo "Rapport de couverture :"
python - <<'PY'
import csv
rows = [r for r in csv.DictReader(open('target/site/jacoco/jacoco.csv', encoding='utf-8'))
        if not (r['PACKAGE'].endswith('patterns') and r['CLASS'] == 'Demo')]
couvertes = sum(int(r['LINE_COVERED']) for r in rows)
manquees = sum(int(r['LINE_MISSED']) for r in rows)
print(f"  lignes : {couvertes}/{couvertes + manquees} = {100 * couvertes / (couvertes + manquees):.1f} %")
print(f"  classes analysées : {len(rows)}")
PY
