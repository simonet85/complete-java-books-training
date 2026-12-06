kill $(pgrep java)
sleep 1
tail -2 catalogue.log
pgrep java || echo "plus aucun java"
