apt-cache search --names-only "openjdk-.*-jre-headless"
apt-cache policy openjdk-17-jre-headless | sed -n "1,3p"
