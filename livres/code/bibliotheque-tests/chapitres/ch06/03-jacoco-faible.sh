mvnq -Pjacoco clean test jacoco:report -Dtest=CalendrierFaible
python resume_jacoco.py Calendrier
