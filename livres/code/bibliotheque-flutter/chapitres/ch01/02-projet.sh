flutter pub get
echo
echo "Sources de l'application :"
find lib -name '*.dart' | sort
echo
find lib -name '*.dart' | xargs wc -l | tail -1
