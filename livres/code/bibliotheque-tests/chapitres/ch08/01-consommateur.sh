mvnq clean test -Dtest=ClientBibliothequePact
python rapport.py
mkdir -p pacts
cp target/pacts/*.json pacts/
python resume_pact.py
