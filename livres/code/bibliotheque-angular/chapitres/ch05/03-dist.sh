python - <<'PY'
from pathlib import Path
for fichier in sorted(Path("web/dist/web/browser").iterdir()):
    print(f"{fichier.stat().st_size:>8}  {fichier.name}")
PY
