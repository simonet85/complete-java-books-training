sleep 30 # @cache
attendre_url localhost:8088/q/health/ready # @cache
for i in 1 2; do curl -s localhost:8088/version; echo; done
