mkdir -p target/profils
RACINE=$(pwd -W)
MSYS_NO_PATHCONV=1 docker run --rm -v "$RACINE:/travail" -w /travail eclipse-temurin:17-jdk \
    java -agentpath:/travail/target/outils/async-profiler-4.6-linux-x64/lib/libasyncProfiler.so=start,event=itimer,interval=1ms,file=/travail/target/profils/cpu.collapsed \
    -cp target/classes fr.exemple.bibliotheque.charge.ChargeCpu 60 2000000 \
    > target/profils/cpu-brut.txt 2>&1
MSYS_NO_PATHCONV=1 docker run --rm -v "$RACINE:/travail" -w /travail eclipse-temurin:17-jdk \
    java -agentpath:/travail/target/outils/async-profiler-4.6-linux-x64/lib/libasyncProfiler.so=start,event=alloc,alloc=1m,file=/travail/target/profils/alloc.collapsed \
    -cp target/classes fr.exemple.bibliotheque.charge.ChargeMemoire G1 4000 256 \
    > target/profils/alloc-brut.txt 2>&1
PYTHONIOENCODING=utf-8 python outils/analyser_profil.py target/profils/cpu.collapsed target/profils/alloc.collapsed
