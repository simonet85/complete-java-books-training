docker build -q -t bibliotheque-ansible ansible/controle
docker run --rm bibliotheque-ansible ansible --version
