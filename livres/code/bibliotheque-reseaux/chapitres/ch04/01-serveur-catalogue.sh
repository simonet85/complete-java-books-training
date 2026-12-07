nohup java -jar catalogue-1.0.jar > /tmp/catalogue-a.log 2>&1 &
timeout 15 sh -c 'until ss -lnt | grep -q ":8080 "; do sleep 0.2; done'   # @cache
ss -lntp | grep 8080
curl -sS http://127.0.0.1:8080/sante
cat /tmp/catalogue-a.log
