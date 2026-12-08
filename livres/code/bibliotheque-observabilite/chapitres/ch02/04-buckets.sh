for i in 1 2 3; do curl -s localhost:8085/livres > /dev/null; done
curl -s localhost:8085/actuator/prometheus | grep 'method="GET"' | grep 'uri="/livres"' \
    | grep '_bucket' | awk 'NR == 1 || $2 != prec { print; prec = $2 }' | sed -n '1,8p'
