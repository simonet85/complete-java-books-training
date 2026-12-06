sleep 30 # @cache
attendre_url localhost:8088/q/health/ready # @cache
for i in 1 2 3 4 5 6; do curl -s localhost:8088/version; echo; done
curl -s localhost:8088/livres; echo
