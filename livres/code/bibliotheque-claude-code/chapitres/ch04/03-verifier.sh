git status --short
git diff --stat -- src/test
mvn -q test
grep -h "Tests run" target/surefire-reports/*.txt
