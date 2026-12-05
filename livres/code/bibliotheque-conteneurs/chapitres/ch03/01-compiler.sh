cd api
env -u MSYS_NO_PATHCONV ./mvnw -q package
ls target/quarkus-app
