sudo systemctl stop catalogue
sudo journalctl -u catalogue --no-pager | tail -4
sudo systemctl start catalogue
