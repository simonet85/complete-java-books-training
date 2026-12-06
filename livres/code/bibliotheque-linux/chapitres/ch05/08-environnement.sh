echo "HOME=$HOME"
echo "PATH=$PATH"
export CATALOGUE_PORT=9090
env | grep CATALOGUE
CATALOGUE_DONNEES=livres.csv nohup java -jar catalogue-1.0.jar > catalogue-9090.log 2>&1 &
sleep 2
curl -s localhost:9090/sante
kill $(pgrep java)
