# Réglages des commandes lancées sous Windows (Git Bash) ; executer.py les charge avant chaque script.
# Git Bash transforme les arguments qui ressemblent à des chemins Linux (/home/awa, /etc/nginx)
# en chemins Windows : pour Docker, il ne faut pas.
export MSYS_NO_PATHCONV=1
export NO_COLOR=1
