# Un « serveur » Linux pour l'atelier : ce qu'Ansible attend d'une machine à gérer.
# Debian 12, un serveur SSH, Python (Ansible en a besoin sur la machine), sudo,
# et un utilisateur « deploy » qui se connecte par clé, jamais par mot de passe.
FROM debian:12-slim
RUN apt-get update \
 && apt-get install -y --no-install-recommends openssh-server python3 sudo \
 && rm -rf /var/lib/apt/lists/* \
 && mkdir /run/sshd \
 && useradd --create-home --shell /bin/bash deploy \
 && echo "deploy ALL=(ALL) NOPASSWD:ALL" > /etc/sudoers.d/deploy \
 && sed -i 's/^#\?PasswordAuthentication.*/PasswordAuthentication no/' /etc/ssh/sshd_config
COPY demarrer.sh /demarrer.sh
EXPOSE 22
CMD ["sh", "/demarrer.sh"]
