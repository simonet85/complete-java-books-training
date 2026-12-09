set -e -o pipefail
java -version 2>&1 | head -1
mvn -version | head -1
curl --version | head -1
python --version
