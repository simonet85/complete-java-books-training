mkdir -p atelier && cd atelier
curl -sSf https://start.spring.io/starter.zip -o bibliotheque-spring.zip \
  -d type=maven-project -d language=java -d bootVersion=4.2.0 -d javaVersion=17 \
  -d groupId=fr.exemple -d artifactId=bibliotheque-spring -d packageName=fr.exemple.bibliotheque \
  -d dependencies=web,data-jpa,validation,oracle,actuator,testcontainers
unzip -q bibliotheque-spring.zip -d bibliotheque-spring
cd bibliotheque-spring
find . -type f -not -path "./.mvn/*" | sort
