kafka topics --create --topic essais --partitions 2
printf 'awa:bonjour\nmoussa:au revoir\nawa:à bientôt\n' \
  | kafka console-producer --topic essais --reader-property parse.key=true --reader-property key.separator=:
kafka console-consumer --topic essais --from-beginning --max-messages 3 \
  --formatter-property print.partition=true --formatter-property print.offset=true --formatter-property print.key=true
