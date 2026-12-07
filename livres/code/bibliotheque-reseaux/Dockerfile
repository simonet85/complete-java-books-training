# Une machine Debian 12 pour l'atelier réseau : outils de diagnostic, nginx, dnsmasq et un JRE 17.
# Les deux machines du livre (serveur et client) utilisent la même image ; leur rôle vient de leur nom.
FROM debian:12
ENV LANG=C.UTF-8 TZ=Europe/Paris
RUN apt-get update \
 && apt-get install -y --no-install-recommends \
        iproute2 iputils-ping dnsutils netcat-openbsd tcpdump openssl ca-certificates \
        curl nginx dnsmasq openjdk-17-jre-headless procps psmisc less sudo \
 && rm -rf /var/lib/apt/lists/* \
 && ln -sf /usr/share/zoneinfo/Europe/Paris /etc/localtime \
 && useradd --create-home --shell /bin/bash awa \
 && echo "awa ALL=(ALL) NOPASSWD:ALL" > /etc/sudoers.d/awa \
 && rm -f /etc/nginx/sites-enabled/default \
 && mkdir -p /atelier
CMD ["sleep", "infinity"]
