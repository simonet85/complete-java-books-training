# Réglages des commandes lancées sous Windows (Git Bash) ; executer.py les charge avant chaque script.
# Git Bash transforme les arguments qui ressemblent à des chemins Linux (/sys/fs/cgroup, /home/awa)
# en chemins Windows : pour Docker, il ne faut pas.
export MSYS_NO_PATHCONV=1
