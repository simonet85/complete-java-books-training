import 'dart:async';

import 'package:material_ui/material_ui.dart';

import 'config.dart';
import 'domaine/livre.dart';
import 'donnees/client_bibliotheque.dart';
import 'etat/alertes_etat.dart';
import 'etat/catalogue_etat.dart';
import 'etat/emprunts_etat.dart';
import 'ui/coquille.dart';
import 'ui/detail_ecran.dart';
import 'ui/theme.dart';

class BibliothequeApp extends StatefulWidget {
  const BibliothequeApp({
    super.key,
    required this.client,
    this.idMembre = 1,
    this.veilleActive = true,
    this.horloge,
  });

  final ClientBibliotheque client;
  final int idMembre;
  final bool veilleActive;
  final DateTime Function()? horloge;

  @override
  State<BibliothequeApp> createState() => _BibliothequeAppState();
}

class _BibliothequeAppState extends State<BibliothequeApp> {
  late final CatalogueEtat _catalogue;
  late final EmpruntsEtat _emprunts;
  late final AlertesEtat _alertes;

  @override
  void initState() {
    super.initState();
    _catalogue = CatalogueEtat(widget.client);
    _emprunts = EmpruntsEtat(
      widget.client,
      widget.idMembre,
      horloge: widget.horloge,
    );
    _alertes = AlertesEtat(widget.client, widget.idMembre);
    unawaited(_catalogue.charger());
    unawaited(_emprunts.charger());
    unawaited(_alertes.charger());
    if (widget.veilleActive) {
      _alertes.demarrerVeille(periode: Config.periodeVeille);
    }
  }

  @override
  void dispose() {
    _alertes.dispose();
    _emprunts.dispose();
    _catalogue.dispose();
    super.dispose();
  }

  Route<dynamic> _route(RouteSettings settings) {
    final nom = settings.name ?? '/';
    if (nom == '/') {
      return _page(
        settings,
        Coquille(
          onglet: 0,
          catalogue: _catalogue,
          emprunts: _emprunts,
          alertes: _alertes,
        ),
      );
    }
    if (nom == '/emprunts') {
      return _page(
        settings,
        Coquille(
          onglet: 1,
          catalogue: _catalogue,
          emprunts: _emprunts,
          alertes: _alertes,
        ),
      );
    }
    if (nom == '/alertes') {
      return _page(
        settings,
        Coquille(
          onglet: 2,
          catalogue: _catalogue,
          emprunts: _emprunts,
          alertes: _alertes,
        ),
      );
    }
    if (nom.startsWith('/livre/')) {
      final argument = settings.arguments;
      return _page(
        settings,
        DetailEcran(
          isbn: nom.substring('/livre/'.length),
          livreInitial: argument is Livre ? argument : null,
          client: widget.client,
          catalogue: _catalogue,
          emprunts: _emprunts,
          alertes: _alertes,
        ),
      );
    }
    return _page(settings, const _EcranInconnu());
  }

  MaterialPageRoute<void> _page(RouteSettings settings, Widget enfant) =>
      MaterialPageRoute<void>(settings: settings, builder: (_) => enfant);

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Bibliothèque',
      debugShowCheckedModeBanner: false,
      theme: themeBibliotheque(),
      onGenerateRoute: _route,
    );
  }
}

class _EcranInconnu extends StatelessWidget {
  const _EcranInconnu();

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Page inconnue')),
    body: Center(
      child: TextButton(
        onPressed: () => Navigator.of(context).pushReplacementNamed('/'),
        child: const Text('Retour au catalogue'),
      ),
    ),
  );
}
