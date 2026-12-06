pwd
git log --oneline
find src -name "*.java"
mvn -q test
grep -h "Tests run" target/surefire-reports/*.txt
