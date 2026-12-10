titre "Porte Gradle : clean build"
gw clean build 2>&1 | grep -E "Task :|BUILD SUCCESSFUL|BUILD FAILED"
echo
titre "Tests exécutés"
python outils/resume_tests.py gradle
