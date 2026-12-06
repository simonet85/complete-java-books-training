sudo DEBIAN_FRONTEND=noninteractive apt-get install --yes --no-install-recommends \
    openjdk-17-jre-headless > installation.log 2>&1
grep -c "^Setting up" installation.log
java -version
command -v java
readlink -f "$(command -v java)"
