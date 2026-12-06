#@ poste
ssh serveur "hostname; whoami; uptime"
echo "Germinal, Zola : à commander" > note.txt
scp note.txt serveur:
ssh serveur cat note.txt
