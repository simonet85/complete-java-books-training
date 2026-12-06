#@ hote
bash catalogue/construire.sh 1.1
docker cp catalogue/catalogue-1.0.jar poste:/home/awa/
docker cp catalogue/catalogue-1.1.jar poste:/home/awa/
docker cp deploiement/deployer.sh poste:/home/awa/
docker exec poste chown awa:awa /home/awa/catalogue-1.0.jar /home/awa/catalogue-1.1.jar /home/awa/deployer.sh
docker exec poste chmod +x /home/awa/deployer.sh
