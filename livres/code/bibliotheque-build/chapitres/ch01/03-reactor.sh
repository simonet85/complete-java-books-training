titre "Ordre du reactor Maven"
mvn -B -DskipTests validate 2>&1 | grep -E "^\[INFO\] Building |BUILD SUCCESS"
