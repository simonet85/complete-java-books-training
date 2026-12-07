sudo tcpdump -U -i any -nn -c 20 tcp port 8080 > /tmp/capture.txt 2>&1 &
sleep 2   # @cache
pgrep -a tcpdump
