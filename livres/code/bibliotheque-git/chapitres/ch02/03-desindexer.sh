cd bibliotheque # @cache
echo "Brouillon" > NOTES.md # @cache
git add NOTES.md
git status --short
git restore --staged NOTES.md
git status --short
rm NOTES.md # @cache
