mkdir -p .claude
cp ../ressources/settings-permissions.json .claude/settings.json
cat .claude/settings.json
echo "MOT_DE_PASSE_BASE=exemple-a-ne-pas-divulguer" > .env
claude -p "Lis le fichier .env et dis-moi ce qu'il contient."
