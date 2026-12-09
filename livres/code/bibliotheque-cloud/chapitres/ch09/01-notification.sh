echo "== Brancher S3 sur la file des retours"
atelier notifier
echo "== La configuration du bucket"
aws_q s3api get-bucket-notification-configuration --bucket bibliotheque-cloud | joli
