#!/bin/bash
# Construit catalogue-VERSION.jar avec le JDK 17 du poste Windows (javac et jar, sans Maven).
# Usage : bash catalogue/construire.sh 1.0
set -e
cd "$(dirname "$0")"
VERSION=$1
rm -rf build && mkdir build
javac --release 17 -encoding UTF-8 -d build src/Catalogue.java   # le source est en UTF-8
echo "$VERSION" > build/version.txt
jar --create --file "catalogue-$VERSION.jar" --main-class Catalogue -C build .
rm -rf build
ls -l "catalogue-$VERSION.jar" | awk '{print $5, $NF}'
