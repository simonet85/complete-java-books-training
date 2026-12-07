CATALOGUE_PORT=8081 CATALOGUE_DONNEES=livres-2.csv \
    nohup java -jar catalogue-1.0.jar > /tmp/catalogue-b.log 2>&1 &
timeout 15 sh -c 'until ss -lnt | grep -q ":8081 "; do sleep 0.2; done'   # @cache
ss -lntp | grep -E ":808[01]"
curl -sS http://127.0.0.1:8081/livres | head -2
