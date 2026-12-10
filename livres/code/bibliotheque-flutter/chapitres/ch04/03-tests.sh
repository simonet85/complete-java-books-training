flutter test test/domaine --reporter json > resultats-tests.json
python outils/resume_tests.py resultats-tests.json --noms
