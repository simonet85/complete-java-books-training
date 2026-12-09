set -e -o pipefail
CLASSPATH="target/classes;$(cat target/cp.txt)"
java -Dfile.encoding=UTF-8 -cp "$CLASSPATH" fr.exemple.bibliotheque.api.grpc.ClientGrpc "$GRPC"
