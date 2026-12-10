titre "POM publié du BOM"
python outils/resume_pom.py \
    build/repo-gradle/fr/exemple/bibliotheque/bibliotheque-bom/1.0.0/bibliotheque-bom-1.0.0.pom

titre "POM publié de l'application"
python outils/resume_pom.py \
    build/repo-gradle/fr/exemple/bibliotheque/bibliotheque-application/1.0.0/bibliotheque-application-1.0.0.pom
