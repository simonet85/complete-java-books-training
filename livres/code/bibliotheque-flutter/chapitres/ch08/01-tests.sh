flutter test test/ui/emprunts_alertes_test.dart --reporter json > resultats-tests.json
python outils/resume_tests.py resultats-tests.json --noms
