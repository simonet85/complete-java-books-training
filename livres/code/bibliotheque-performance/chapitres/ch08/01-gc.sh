rm -rf target/gc && mkdir -p target/gc
for passe in 1 2 3; do
    for nom in Serial Parallel G1 G1_20; do
        case "$nom" in
            Serial) options='-XX:+UseSerialGC' ;;
            Parallel) options='-XX:+UseParallelGC' ;;
            G1) options='-XX:+UseG1GC' ;;
            G1_20) options='-XX:+UseG1GC -XX:MaxGCPauseMillis=20' ;;
        esac
        java $options -Xms128m -Xmx128m -Xlog:gc:file=target/gc/$nom-$passe.log \
            -cp target/classes fr.exemple.bibliotheque.charge.ChargeMemoire $nom 32000 256 \
            > target/gc/$nom-$passe.txt
    done
done
PYTHONIOENCODING=utf-8 python outils/analyser_gc.py target/gc
