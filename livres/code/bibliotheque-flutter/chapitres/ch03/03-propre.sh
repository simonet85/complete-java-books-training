flutter analyze
echo
flutter test test/ui/catalogue_test.dart --reporter json > resultats-tests.json
python outils/resume_tests.py resultats-tests.json --noms
