echo "messages du topic emprunts, relus depuis le debut par un nouveau groupe :"
kafka console-consumer --topic emprunts --from-beginning --max-messages 2 \
    --group lecture-$RANDOM
