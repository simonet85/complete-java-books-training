cd atelier/bibliotheque-spring
grep -E "<artifactId>|<version>" pom.xml | sed -n '1,16p'
