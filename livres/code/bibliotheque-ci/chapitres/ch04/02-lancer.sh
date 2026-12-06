docker run -d --name bibliotheque-jenkins -p 8090:8080 \
  -e MOT_DE_PASSE_ADMIN=bibliotheque \
  -v bibliotheque-jenkins:/var/jenkins_home \
  -v "$(pwd -W)/atelier/bibliotheque:/depot:ro" \
  -v /var/run/docker.sock:/var/run/docker.sock --group-add 0 \
  bibliotheque-jenkins
attendre_jenkins # @cache
