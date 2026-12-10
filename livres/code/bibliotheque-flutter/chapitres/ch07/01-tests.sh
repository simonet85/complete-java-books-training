flutter test test/ui --plain-name "emprunte un livre" --reporter json > resultats-tests.json
python outils/resume_tests.py resultats-tests.json --noms
