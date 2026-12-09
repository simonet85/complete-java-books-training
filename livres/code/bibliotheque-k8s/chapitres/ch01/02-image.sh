echo "== Compiler et tester le service"
(unset MSYS_NO_PATHCONV; mvn -q package)
ls -lh target/bibliotheque-k8s-1.0.0.jar
echo "== Construire l'image"
docker build -t bibliotheque-k8s:1.0 . 2>&1 | tail -n 8
echo "== Charger l'image dans le noeud kind"
"$KIND" load docker-image bibliotheque-k8s:1.0 --name biblio
echo "== L'image vue par containerd"
docker exec biblio-control-plane crictl images | grep bibliotheque
