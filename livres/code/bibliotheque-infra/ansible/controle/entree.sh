# La clé privée arrive par un dossier partagé avec Windows, où les droits Unix ne
# tiennent pas : ssh la refuserait (« unprotected private key »). On la recopie avec
# les bons droits, si elle existe, puis on lance la commande demandée.
if [ -f /cles/id_ed25519 ]; then
    mkdir -p /root/.ssh
    cp /cles/id_ed25519 /root/.ssh/id_ed25519
    chmod 600 /root/.ssh/id_ed25519
fi
exec "$@"
