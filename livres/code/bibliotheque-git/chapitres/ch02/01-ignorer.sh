cd bibliotheque
mkdir -p target/classes && echo binaire > target/classes/Livre.class # @cache
git status --short
printf 'target/\n*.class\n' > .gitignore
git status --short
git add .gitignore
git commit -m "Ignore les fichiers compilés"
