mkdir -p target/gc
java -XX:+UseG1GC -Xms128m -Xmx128m -Xlog:gc:file=target/gc/demo.log \
    -cp target/classes fr.exemple.bibliotheque.charge.ChargeMemoire demo 4000 256 \
    > target/gc/demo.txt
cat target/gc/demo.txt
echo "--- premières pauses ---"
grep 'Pause' target/gc/demo.log | head -6
echo "--- dernières pauses ---"
grep 'Pause' target/gc/demo.log | tail -3
