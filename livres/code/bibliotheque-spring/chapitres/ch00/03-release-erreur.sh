cd atelier
curl -sSf https://start.spring.io/starter.zip -o essai.zip \
  -d type=maven-project -d bootVersion=4.2.0.RELEASE -d dependencies=web
unzip -q essai.zip -d essai && cd essai
grep -A1 "spring-boot-starter-parent" pom.xml
./mvnw -q validate 2>&1 | grep -m1 "Non-resolvable parent POM" | cut -c1-150
