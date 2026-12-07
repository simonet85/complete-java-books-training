ss -lntp 'sport = :8081'
kill "$(ss -lntp 'sport = :8081' | grep -o 'pid=[0-9]*' | cut -d= -f2)"
sleep 1   # @cache
ss -lntp | grep -E ":808[01]"
for i in 1 2 3 4; do
    curl -sS http://127.0.0.1:8082/livres | sed -n 2p
done
sudo tail -2 /var/log/nginx/error.log
