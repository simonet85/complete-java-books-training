sudo mkdir /srv/partage
sudo chown awa:bibliothecaires /srv/partage
sudo chmod 2770 /srv/partage
ls -ld /srv/partage
echo "acheter : Germinal" > /srv/partage/achats.txt
chmod 640 /srv/partage/achats.txt
ls -l /srv/partage
sudo -u koffi cat /srv/partage/achats.txt
