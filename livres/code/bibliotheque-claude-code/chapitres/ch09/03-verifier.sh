git status --short
git diff --stat
mvn -q test
grep -h "Tests run" target/surefire-reports/*.txt
echo "double dans src/main : $(grep -r -w -c double src/main | awk -F: '{s += $2} END {print s}')"
