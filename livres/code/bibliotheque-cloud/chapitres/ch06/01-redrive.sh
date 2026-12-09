echo "== La politique de lettre morte"
URL_FILE=$(aws_q sqs get-queue-url --queue-name emprunts-file --output text --query QueueUrl)
aws_q sqs get-queue-attributes --queue-url "$URL_FILE" --attribute-names RedrivePolicy VisibilityTimeout --output json | joli
