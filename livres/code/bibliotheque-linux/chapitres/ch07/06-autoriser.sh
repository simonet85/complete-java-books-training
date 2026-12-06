#@ hote
docker exec poste cat /home/awa/.ssh/id_ed25519.pub \
  | docker exec -i -u awa serveur sh -c "mkdir -p ~/.ssh && cat >> ~/.ssh/authorized_keys"
docker exec -u awa serveur sh -c "chmod 700 ~/.ssh && chmod 600 ~/.ssh/authorized_keys && ls -la ~/.ssh"
