kafka console-consumer --topic bibliotheque.emprunts --from-beginning --max-messages 2 \
  --formatter-property print.partition=true --formatter-property print.key=true
