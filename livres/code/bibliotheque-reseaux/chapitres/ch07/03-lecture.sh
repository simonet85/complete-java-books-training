sleep 10   # @cache
sudo pkill tcpdump || true
sleep 1   # @cache
pgrep -a tcpdump || echo "plus de capture en cours"
wc -l /tmp/capture.txt
cat /tmp/capture.txt
