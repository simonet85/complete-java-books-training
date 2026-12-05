git init --bare depot-central.git
cd bibliotheque
git remote add origin ../depot-central.git
git push -u origin main
git remote -v
