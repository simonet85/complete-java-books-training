sudo systemctl disable --now catalogue 2>&1
sudo rm /etc/systemd/system/catalogue.service
sudo ./deploiement/preparer-serveur.sh 2>&1
