# Fonctions communes aux chapitres du tome 27.
export LANG=C.UTF-8
export LC_ALL=C.UTF-8
export DOCKER_CLI_HINTS=false
export NO_COLOR=1

JAR=target/bibliotheque-cloud-1.0.jar
AWS_ENDPOINT_URL=${AWS_ENDPOINT_URL:-http://127.0.0.1:4566}
export JAR AWS_ENDPOINT_URL

atelier() { java -Dfile.encoding=UTF-8 -jar "$JAR" "$@"; }
aws_q() { docker compose exec -T localstack awslocal --region eu-west-3 "$@"; }
joli() { python -c "import sys, json; print(json.dumps(json.load(sys.stdin), indent=2, ensure_ascii=False))"; }
attendre() { python -c "import sys, time; time.sleep(float(sys.argv[1]))" "$1"; }
