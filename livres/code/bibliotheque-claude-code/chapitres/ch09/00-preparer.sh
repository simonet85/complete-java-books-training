cp ../ressources/CLAUDE.md .
mkdir -p .claude/skills plans
cp -r ../ressources/skills/revue .claude/skills/
git add --all && git commit -q -m "CLAUDE.md et skill de revue"
git log --oneline
