# Au démarrage : la clé publique reçue par Terraform (variable CLE_PUBLIQUE) devient
# la seule façon d'entrer, puis le serveur SSH tourne au premier plan.
mkdir -p /home/deploy/.ssh
echo "$CLE_PUBLIQUE" > /home/deploy/.ssh/authorized_keys
chown -R deploy:deploy /home/deploy/.ssh
chmod 700 /home/deploy/.ssh && chmod 600 /home/deploy/.ssh/authorized_keys
exec /usr/sbin/sshd -D -e
