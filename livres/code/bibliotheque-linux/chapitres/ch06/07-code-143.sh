sudo mkdir -p /etc/systemd/system/catalogue.service.d
printf "[Service]\nSuccessExitStatus=143\n" | sudo tee /etc/systemd/system/catalogue.service.d/java.conf
sudo systemctl daemon-reload
sudo systemctl restart catalogue
sleep 2
sudo systemctl stop catalogue
sudo journalctl -u catalogue --no-pager | tail -2
sudo systemctl start catalogue
