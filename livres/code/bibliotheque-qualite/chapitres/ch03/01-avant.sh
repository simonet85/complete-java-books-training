mvnq -Pavant clean compile spotbugs:spotbugs
python qualite/resume.py spotbugs target/spotbugsXml.xml --seulement avant --max 12
