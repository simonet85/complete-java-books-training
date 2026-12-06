# Le poste de contrôle d'Ansible : Ansible ne s'installe pas sous Windows,
# on le fait tourner dans un conteneur Linux, sur le réseau des serveurs.
FROM python:3.12-slim
RUN apt-get update \
 && apt-get install -y --no-install-recommends openssh-client rsync \
 && rm -rf /var/lib/apt/lists/* \
 && pip install --no-cache-dir ansible-core==2.18.*
COPY entree.sh /entree.sh
# Le dossier /ansible vient de Windows : Ansible le croit modifiable par tous et, par sécurité,
# ignorerait son ansible.cfg. Un chemin donné explicitement est toujours lu.
ENV ANSIBLE_CONFIG=/ansible/ansible.cfg ANSIBLE_NOCOLOR=1
WORKDIR /ansible
ENTRYPOINT ["sh", "/entree.sh"]
