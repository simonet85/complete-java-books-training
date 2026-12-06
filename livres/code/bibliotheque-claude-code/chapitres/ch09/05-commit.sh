git add src
git diff --cached | claude -p "Écris le message de commit de ce changement, en français : une ligne de 60 caractères au plus, une ligne vide, puis deux phrases d'explication. Rien d'autre." --output-format text > message.txt
git commit -q -F message.txt
rm message.txt   # @cache
git log --format="%h %an : %s" -3
git status --short
