set -e -o pipefail
if ! mvn -q -Dtest=ContratOpenApiTest,LivreGraphqlTest,LivreGrpcServiceTest test \
    > target/contrat-tests.log 2>&1; then
  tail -40 target/contrat-tests.log
  exit 1
fi
for classe in ContratOpenApiTest LivreGraphqlTest LivreGrpcServiceTest; do
  grep -h "Tests run" target/surefire-reports/*"$classe".txt \
    | sed "s/^/$classe : /"
done
