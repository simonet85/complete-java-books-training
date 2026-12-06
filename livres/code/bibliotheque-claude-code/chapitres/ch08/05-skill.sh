mkdir -p .claude/skills
cp -r ../ressources/skills/revue .claude/skills/
claude -p "/revue" --allowedTools "Bash(git diff*)" "Bash(git status*)"
