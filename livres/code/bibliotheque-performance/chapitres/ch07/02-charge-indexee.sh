mvn -q gatling:test -Dmode=indexe \
    -Dgatling.simulationClass=fr.exemple.bibliotheque.charge.SimulationRecherche \
    > target/gatling-indexe-brut.txt 2>&1
cp "target/gatling/$(cat target/gatling/lastRun.txt)/js/stats.js" target/gatling-indexe.js
PYTHONIOENCODING=utf-8 python outils/comparer_gatling.py target/gatling-lent.js target/gatling-indexe.js
