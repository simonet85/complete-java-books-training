(cd api && env -u MSYS_NO_PATHCONV ./mvnw -q package)
docker build -t bibliotheque-api:1.0 api 2>&1 | grep -E '^#[0-9]+ (\[[0-9]/[0-9]\]|CACHED)'
