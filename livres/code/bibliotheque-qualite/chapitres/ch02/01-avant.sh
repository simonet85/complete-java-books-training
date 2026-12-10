mvnq clean checkstyle:checkstyle
python qualite/resume.py checkstyle target/checkstyle-result.xml --max 12
