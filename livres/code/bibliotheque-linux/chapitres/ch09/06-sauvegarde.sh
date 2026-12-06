systemctl list-timers sauvegarde-catalogue.timer --no-pager
sudo systemctl start sauvegarde-catalogue.service
sudo journalctl -u sauvegarde-catalogue --no-pager | grep archive
sudo ls /var/backups/catalogue
