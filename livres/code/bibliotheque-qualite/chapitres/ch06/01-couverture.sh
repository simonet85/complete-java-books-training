mvnq clean test jacoco:report
python qualite/resume.py jacoco target/site/jacoco/jacoco.xml
