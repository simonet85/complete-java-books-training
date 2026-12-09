set -e -o pipefail
grep -E '^(service|  rpc|message)' src/main/proto/livre.proto | sed 's/ {$//'
echo
echo "messages générés : $(grep -c '^message' src/main/proto/livre.proto)"
echo "classes Java     : $(find target/generated-sources/protobuf -name '*.java' | wc -l)"
