// ignore_for_file: avoid_print
sealed class Etat {
  const Etat();
}

class Chargement extends Etat {
  const Chargement();
}

class Pret extends Etat {
  const Pret(this.livres);

  final List<String> livres;
}

class Erreur extends Etat {
  const Erreur(this.message);

  final String message;
}

typedef Fiche = ({String titre, int annee});

void main() {
  const fiches = <Fiche>[
    (titre: 'L\'Étranger', annee: 1942),
    (titre: 'Germinal', annee: 1885),
    (titre: 'Candide', annee: 1759),
  ];

  final modernes = [
    for (final f in fiches)
      if (f.annee >= 1900) f.titre,
  ];
  print('modernes : $modernes');

  final parAnnee = {for (final f in fiches) f.titre: f.annee};
  print('index : $parAnnee');

  final (premier, dernier) = (fiches.first, fiches.last);
  print('bord : ${premier.titre} … ${dernier.titre}');

  for (final etat in [
    const Chargement(),
    const Pret(['Candide']),
    const Erreur('réseau injoignable'),
  ]) {
    print(switch (etat) {
      Chargement() => 'chargement…',
      Pret(:final livres) => '${livres.length} livre(s) disponible(s)',
      Erreur(:final message) => 'erreur : $message',
    });
  }
}
