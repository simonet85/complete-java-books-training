echo "== L'arborescence du chart"
find helm/bibliotheque -maxdepth 2 -type f | sort
echo "== Verifier le chart"
"$HELM" lint "$CHART"
echo "== Les objets que le chart produirait"
"$HELM" template bibliotheque "$CHART" -n "$NS" | grep '^kind:' | sort
echo "== Les valeurs par defaut (extrait)"
"$HELM" show values "$CHART" | sed -n '1,36p'
