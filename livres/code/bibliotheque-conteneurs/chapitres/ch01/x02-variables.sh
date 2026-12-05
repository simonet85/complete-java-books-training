docker rm -f bibliotheque-oracle bibliotheque-oracle-2 > /dev/null # @cache
docker image inspect gvenzl/oracle-xe:21-slim-faststart --format '{{range .Config.Env}}{{println .}}{{end}}'
