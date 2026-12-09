# Télécharge async-profiler 4.6 pour Linux si le binaire n'est pas déjà présent.
set -e

RACINE=target/outils/async-profiler-4.6-linux-x64
ARCHIVE=target/outils/async-profiler-4.6-linux-x64.tar.gz

if ! docker image inspect eclipse-temurin:17-jdk >/dev/null 2>&1; then
    docker pull eclipse-temurin:17-jdk
fi
if [ -f "$RACINE/lib/libasyncProfiler.so" ]; then
    exit 0
fi
mkdir -p target/outils
curl -sSL --max-time 180 -o "$ARCHIVE" \
    https://github.com/async-profiler/async-profiler/releases/download/v4.6/async-profiler-4.6-linux-x64.tar.gz
tar -xzf "$ARCHIVE" -C target/outils
