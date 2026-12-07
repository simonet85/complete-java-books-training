rm -rf api/src/main/resources/static
mkdir -p api/src/main/resources/static
cp -r web/dist/web/browser/. api/src/main/resources/static/
echo "Fichiers remis à Spring :"
ls api/src/main/resources/static
