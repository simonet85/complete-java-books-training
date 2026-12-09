java -jar target/benchmarks.jar 'CatalogueBenchmark.(titreLineaire|titreIndexe)' \
    -wi 2 -i 3 -f 1 -w 500ms -r 500ms -prof gc \
    -rf json -rff target/jmh-gc.json > target/jmh-gc-brut.txt 2>&1
PYTHONIOENCODING=utf-8 python outils/analyser_jmh_gc.py target/jmh-gc.json
