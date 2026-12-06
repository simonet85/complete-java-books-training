sudo tee /etc/systemd/system/catalogue.service > /dev/null <<FIN
[Unit]
Description=Le catalogue de la bibliothèque (version d essai)
After=network.target

[Service]
User=awa
WorkingDirectory=/home/awa
Environment=CATALOGUE_DONNEES=/home/awa/livres.csv LANG=C.UTF-8
ExecStart=/usr/bin/java -jar /home/awa/catalogue-1.0.jar
Restart=on-failure
RestartSec=2

[Install]
WantedBy=multi-user.target
FIN
sudo systemctl daemon-reload
sudo systemctl start catalogue
sleep 2
systemctl status catalogue --no-pager | head -9
