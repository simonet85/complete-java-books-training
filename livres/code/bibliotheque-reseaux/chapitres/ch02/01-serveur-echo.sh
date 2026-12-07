nohup java -cp outils-reseau.jar ServeurEcho 9000 > /tmp/echo.log 2>&1 &
timeout 10 sh -c 'until ss -lnt | grep -q ":9000 "; do sleep 0.2; done'   # @cache
ss -lntp | grep 9000
cat /tmp/echo.log
