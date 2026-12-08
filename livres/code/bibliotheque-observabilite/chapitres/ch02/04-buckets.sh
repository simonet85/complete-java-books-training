for i in 1 2 3; do curl -s localhost:8085/livres > /dev/null; done
curl -s localhost:8085/actuator/prometheus | grep 'uri="/livres"' | grep '_bucket' | sed -n '1,6p'
