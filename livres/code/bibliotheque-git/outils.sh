# Fonctions utilisées par les lignes « # @cache » des scripts (préparatifs non imprimés).

# Copie une version des fichiers d'exemple dans le dossier courant (simule l'éditeur).
copier() {
    cp -r "$FICHIERS/$1/." .
}
