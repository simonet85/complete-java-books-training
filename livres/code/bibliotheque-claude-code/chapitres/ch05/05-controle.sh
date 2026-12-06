git diff --stat
echo "LocalDate.now() dans src/main : $(grep -r -c 'LocalDate.now()' src/main | awk -F: '{s += $2} END {print s}')"
git diff -- src/main | grep "^+" | grep -v "^+++"
