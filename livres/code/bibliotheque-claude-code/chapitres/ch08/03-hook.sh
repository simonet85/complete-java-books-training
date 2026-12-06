mkdir -p .claude/hooks
cp ../ressources/settings-hook.json .claude/settings.json
cp ../ressources/hooks/proteger-tests.sh .claude/hooks/
cat .claude/settings.json
git add .claude && git commit -q -m "Hook : protéger les tests"
