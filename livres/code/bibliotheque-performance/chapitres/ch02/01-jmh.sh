java -jar target/benchmarks.jar -wi 3 -i 5 -f 1 -w 1s -r 1s \
    -rf json -rff target/jmh-resultat.json > target/jmh-brut.txt 2>&1
PYTHONIOENCODING=utf-8 python outils/analyser_jmh.py target/jmh-resultat.json
