import 'dart:convert';

import 'package:flutter/material.dart';
import 'package:http/http.dart' as http;

void main() {
  runApp(MaterialApp(home: EcranAvant()));
}

class EcranAvant extends StatefulWidget {
  @override
  _EcranAvantState createState() => _EcranAvantState();
}

class _EcranAvantState extends State<EcranAvant> {
  var livres = [];
  var chargement = false;

  @override
  void initState() {
    super.initState();
    charger();
  }

  void charger() async {
    this.chargement = true;
    var reponse = await http.get(Uri.parse('http://127.0.0.1:8093/livres'));
    if (reponse.statusCode != 200) return;
    this.livres = jsonDecode(reponse.body);
    setState(() {
      chargement = false;
    });
  }

  void emprunter(String isbn) async {
    await http.post(
      Uri.parse('http://127.0.0.1:8093/emprunts'),
      body: jsonEncode({'isbn': isbn, 'idMembre': 1}),
    );
    print('emprunt envoyé pour $isbn');
    Navigator.pop(context);
  }

  void detail(String isbn) async {
    await Future<void>.delayed(const Duration(milliseconds: 200));
    Navigator.push(
      context,
      MaterialPageRoute(builder: (_) => EcranAvant()),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text('Catalogue')),
      body: chargement
          ? CircularProgressIndicator()
          : ListView.builder(
              itemCount: livres.length,
              itemBuilder: (context, i) {
                return ListTile(
                  title: Text(livres[i]['titre']),
                  subtitle: Text(livres[i]['auteur'] +
                      ' - ' +
                      livres[i]['annee'].toString()),
                  onTap: () {
                    detail(livres[i]['isbn']);
                  },
                );
              },
            ),
    );
  }
}
