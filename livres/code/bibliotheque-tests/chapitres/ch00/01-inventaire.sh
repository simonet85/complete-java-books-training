printf 'classes principales : %s\n' "$(find src/main/java -name '*.java' | wc -l | tr -d ' ')"
printf 'fichiers de test   : %s\n' "$(find src/test/java -name '*.java' | wc -l | tr -d ' ')"
printf 'scripts de campagne: %s\n' "$(find chapitres -name '*.sh' | wc -l | tr -d ' ')"
