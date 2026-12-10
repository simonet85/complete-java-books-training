mvnq -Pavant clean compile pmd:pmd
python qualite/resume.py pmd target/pmd.xml --seulement avant --max 10
