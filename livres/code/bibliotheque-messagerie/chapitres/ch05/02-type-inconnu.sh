printf '%s\n' '{"type": "PRET", "idEmprunt": 9, "idMembre": 1, "isbn": "9782070408504", "titre": "Candide", "date": "2026-12-01", "joursDeRetard": 0}' \
  | kafka console-producer --topic bibliotheque.emprunts
sleep 6 # @cache
grep -E "Record in retry|vers bibliotheque" notifications-8081.log | tail -3
