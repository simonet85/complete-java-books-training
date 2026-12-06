kafka consumer-groups --describe --group notifications | awk '{print $2, $3, $4, $5, $6}' | column -t
