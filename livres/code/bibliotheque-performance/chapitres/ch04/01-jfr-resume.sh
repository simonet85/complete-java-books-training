mkdir -p target/jfr
java -XX:StartFlightRecording=filename=target/jfr/cpu.jfr,settings=profile,dumponexit=true \
    -cp target/classes fr.exemple.bibliotheque.charge.ChargeCpu 60 2000000 \
    > target/jfr/cpu-sortie.txt 2> target/jfr/cpu-jfr.txt
java -XX:StartFlightRecording=filename=target/jfr/alloc.jfr,settings=profile,dumponexit=true \
    -cp target/classes fr.exemple.bibliotheque.charge.ChargeMemoire G1 4000 256 \
    > target/jfr/alloc-sortie.txt 2> target/jfr/alloc-jfr.txt
cat target/jfr/cpu-sortie.txt target/jfr/alloc-sortie.txt
echo "--- CPU ---"
jfr summary target/jfr/cpu.jfr | grep -E 'jdk\.(ExecutionSample|ObjectAllocationSample|GarbageCollection|JavaMonitorEnter|ThreadPark)'
echo "--- allocations ---"
jfr summary target/jfr/alloc.jfr | grep -E 'jdk\.(ExecutionSample|ObjectAllocationSample|GarbageCollection|JavaMonitorEnter|ThreadPark)'
