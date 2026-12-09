echo "== Le banc LocalStack"
curl -sf http://127.0.0.1:4566/_localstack/health | python -c "import sys,json; s=json.load(sys.stdin)['services']; print(' '.join(f'{nom}={s[nom]}' for nom in ('s3','sqs','dynamodb','lambda','iam','sts','logs')))"
docker compose ps --format '{{.Service}} {{.Status}}'
echo "== L'identite et le compte"
aws_q sts get-caller-identity
echo "== Les services vus par le client"
atelier sante
