titre "Deux constructions propres du même module"
mkdir -p sorties/_tmp
mvn -B -q -pl domaine -am clean package
cp domaine/target/bibliotheque-domaine-1.0.0.jar sorties/_tmp/premier.jar
mvn -B -q -pl domaine -am clean package
cp domaine/target/bibliotheque-domaine-1.0.0.jar sorties/_tmp/second.jar

sha256sum sorties/_tmp/premier.jar sorties/_tmp/second.jar
if cmp -s sorties/_tmp/premier.jar sorties/_tmp/second.jar; then
    echo "Identiques octet pour octet : $(( $(wc -c < sorties/_tmp/premier.jar) )) octets"
else
    echo "Différents : la construction n'est pas reproductible"
    exit 1
fi
rm -rf sorties/_tmp
