demarrer_kafka
echo
echo "creation du topic emprunts :"
kafka topics --create --topic emprunts --partitions 1 --replication-factor 1
echo
echo "topics presents :"
kafka topics --list
