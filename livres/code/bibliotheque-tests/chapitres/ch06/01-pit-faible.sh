mvnq clean test-compile org.pitest:pitest-maven:mutationCoverage \
    -DtargetClasses=bibliotheque.outils.Calendrier \
    -DtargetTests=bibliotheque.outils.CalendrierFaible >/dev/null 2>&1
python resume_pit.py
