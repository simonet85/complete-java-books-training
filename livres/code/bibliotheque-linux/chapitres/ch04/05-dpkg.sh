dpkg -l openjdk-17-jre-headless | tail -1
dpkg -L openjdk-17-jre-headless | grep -c "^/usr/lib/jvm"
dpkg -S /usr/bin/curl
