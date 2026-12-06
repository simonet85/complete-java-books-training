sudo useradd --create-home --shell /bin/bash koffi
sudo groupadd bibliothecaires
sudo usermod --append --groups bibliothecaires awa
sudo usermod --append --groups bibliothecaires koffi
getent group bibliothecaires
id koffi
