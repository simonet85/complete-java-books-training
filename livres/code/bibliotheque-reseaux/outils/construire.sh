#!/bin/bash
# Construit outils-reseau.jar avec le JDK 17 du poste Windows (javac et jar, sans Maven).
set -e
cd "$(dirname "$0")"
rm -rf build && mkdir build
javac --release 17 -encoding UTF-8 -d build src/*.java
jar --create --file outils-reseau.jar -C build .
rm -rf build
ls -l outils-reseau.jar | awk '{print $5, $NF}'
