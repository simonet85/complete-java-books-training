cd bibliotheque # @cache
printf '*.java text eol=lf\n*.md text eol=lf\n*.sh text eol=lf\n*.cmd text eol=crlf\n' > .gitattributes
git add .gitattributes
git commit -m "Fins de ligne : LF dans le dépôt, CRLF pour les scripts Windows"
git ls-files --eol
