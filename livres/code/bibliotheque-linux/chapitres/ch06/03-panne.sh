sudo kill -9 $(pgrep java)
sleep 4
sudo journalctl -u catalogue --no-pager | grep -E "status=9|Scheduled restart|démarré" | tail -3
systemctl is-active catalogue
