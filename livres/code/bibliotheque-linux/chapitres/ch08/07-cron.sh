echo "* * * * * /home/awa/scripts/verifier.sh >> /home/awa/verification.log 2>&1" | crontab -
crontab -l
systemctl is-active cron
sleep 70
cat verification.log
crontab -r
