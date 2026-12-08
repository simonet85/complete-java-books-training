curl -s localhost:8085/actuator/prometheus | grep -E "^(jvm_memory_used_bytes|http_server_requests_seconds_count|bibliotheque_livres)" | sed -n '1,8p'
