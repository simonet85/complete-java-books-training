echo "== Les clusters kind connus"
"$KIND" get clusters || true
echo "== Creation du cluster biblio"
if "$KIND" get clusters | grep -qx biblio; then
    echo "le cluster biblio existe deja"
else
    "$KIND" create cluster --name biblio --wait 180s > /tmp/kind-creation.log 2>&1
    tail -n 8 /tmp/kind-creation.log
fi
echo "== Le contexte courant"
kubectl config current-context
echo "== Le plan de controle"
kubectl cluster-info
echo "== Le noeud"
kubectl get nodes -o wide
echo "== Les versions"
kubectl version
