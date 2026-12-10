flutter analyze
flutter test --coverage --reporter json > resultats-tests.json
python outils/resume_tests.py resultats-tests.json
python outils/resume_lcov.py coverage/lcov.info
