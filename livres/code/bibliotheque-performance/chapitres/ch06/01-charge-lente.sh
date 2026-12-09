mvn -q gatling:test -Dmode=lent \
    -Dgatling.simulationClass=fr.exemple.bibliotheque.charge.SimulationRecherche \
    > target/gatling-lent-brut.txt 2>&1
cp "target/gatling/$(cat target/gatling/lastRun.txt)/js/stats.js" target/gatling-lent.js
PYTHONIOENCODING=utf-8 python outils/resumer_gatling.py lent target/gatling-lent.js
