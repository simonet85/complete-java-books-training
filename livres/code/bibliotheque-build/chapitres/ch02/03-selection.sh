titre "Sélection -pl cli,bom -am"
mvn -B -pl cli,bom -am -DskipTests clean package 2>&1 \
    | grep -E "^\[INFO\] Building |BUILD SUCCESS"
echo
echo "Le parent, le BOM et les amonts du CLI sont construits."
echo "Un BOM importé n'est pas un amont au sens de -am : il faut le nommer."
