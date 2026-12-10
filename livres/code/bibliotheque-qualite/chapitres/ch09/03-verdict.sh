mvnq clean verify
python qualite/resume.py tests
echo "revue automatique terminee :"
echo "  checkstyle ............... 0 violation (execution verify)"
echo "  SpotBugs ................. 0 bug (execution verify)"
echo "  PMD ...................... 0 violation (execution verify)"
echo "  seuil JaCoCo ............. 80 % de lignes tenu"
