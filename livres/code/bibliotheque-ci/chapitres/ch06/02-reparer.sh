cd atelier/bibliotheque
git revert --no-edit HEAD > /dev/null
cd ../..
jenkins_cli build bibliotheque -s -v | grep -E "Finished|Completed"
