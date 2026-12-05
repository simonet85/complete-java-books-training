docker image ls bibliotheque-api
docker image history bibliotheque-api:1.0 --format '{{.Size}}\t{{.CreatedBy}}' | head -n 12 | cut -c1-95
