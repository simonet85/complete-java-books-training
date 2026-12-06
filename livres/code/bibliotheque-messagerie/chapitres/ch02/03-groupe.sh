kafka console-consumer --topic essais --group lecteurs --from-beginning --max-messages 3 | tail -1
printf 'fatou:salut\n' | kafka console-producer --topic essais --reader-property parse.key=true --reader-property key.separator=:
kafka consumer-groups --describe --group lecteurs | grep -E '^(GROUP|lecteurs)' | awk '{print $2, $3, $4, $5, $6}' | column -t
kafka consumer-groups --group lecteurs --topic essais --reset-offsets --to-earliest --execute
