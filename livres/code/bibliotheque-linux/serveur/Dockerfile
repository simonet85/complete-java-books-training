# Une machine Linux pour l'atelier : Debian 12, démarrée par systemd comme un vrai serveur.
# On y travaille sous l'utilisateur « awa », qui a le droit d'utiliser sudo.
# Java n'est PAS installé : on l'installe au chapitre 5, avec apt.
FROM debian:12
ENV LANG=C.UTF-8 TZ=Europe/Paris
RUN apt-get update \
 && apt-get install -y --no-install-recommends \
        systemd systemd-sysv dbus sudo openssh-server openssh-client \
        procps psmisc iproute2 iputils-ping curl less nano file cron \
 && rm -rf /var/lib/apt/lists/* \
 && ln -sf /usr/share/zoneinfo/Europe/Paris /etc/localtime \
 && systemctl mask getty@tty1.service console-getty.service systemd-logind.service \
 && useradd --create-home --shell /bin/bash awa \
 && echo "awa ALL=(ALL) NOPASSWD:ALL" > /etc/sudoers.d/awa \
 && sed -i 's/^#\?PasswordAuthentication.*/PasswordAuthentication no/' /etc/ssh/sshd_config
STOPSIGNAL SIGRTMIN+3
CMD ["/sbin/init"]
