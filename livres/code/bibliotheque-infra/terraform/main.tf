# L'infrastructure de la bibliothèque, dans Docker : un réseau, la base, des serveurs.

resource "docker_network" "bibliotheque" {
  name = "bibliotheque-infra"
}

# --- La base Oracle -------------------------------------------------------------------

resource "docker_image" "oracle" {
  name         = "gvenzl/oracle-xe:21-slim-faststart"
  keep_locally = true   # destroy ne supprime pas l'image (5,9 Go à retélécharger sinon)
}

resource "docker_volume" "oracle" {
  name = "bibliotheque-infra-oracle"
}

resource "docker_container" "oracle" {
  name  = "infra-oracle"
  image = docker_image.oracle.image_id
  env = [
    "ORACLE_PASSWORD=${var.mot_de_passe_oracle}",
    "APP_USER=bibliotheque",
    "APP_USER_PASSWORD=${var.mot_de_passe_oracle}",
  ]
  networks_advanced {
    name = docker_network.bibliotheque.name
  }
  volumes {
    volume_name    = docker_volume.oracle.name
    container_path = "/opt/oracle/oradata"
  }
  healthcheck {
    test     = ["CMD", "healthcheck.sh"]
    interval = "10s"
    retries  = 30
  }
  wait         = true   # apply attend que la base soit « en bonne santé »
  wait_timeout = 300
  # destroy laisse 30 s à Oracle pour s'arrêter proprement, au lieu de le tuer aussitôt
  destroy_grace_seconds = 30
}

# --- La clé SSH qui ouvre les serveurs à Ansible ---------------------------------------

resource "tls_private_key" "deploy" {
  algorithm = "ED25519"
}

resource "local_sensitive_file" "cle_privee" {
  content  = tls_private_key.deploy.private_key_openssh
  filename = "${path.module}/../ansible/cles/id_ed25519"
}

# --- Les serveurs : deux pour l'API, un répartiteur de charge --------------------------

resource "docker_image" "serveur" {
  name = "bibliotheque-serveur:1"
  build {
    context = "${path.module}/../serveur"
  }
}

resource "docker_container" "api" {
  count = var.serveurs_api            # autant de serveurs que demandé
  name  = "infra-api-${count.index + 1}"
  image = docker_image.serveur.image_id
  env   = ["CLE_PUBLIQUE=${tls_private_key.deploy.public_key_openssh}"]
  networks_advanced {
    name = docker_network.bibliotheque.name
  }
}

resource "docker_container" "repartiteur" {
  name  = "infra-repartiteur"
  image = docker_image.serveur.image_id
  env   = ["CLE_PUBLIQUE=${tls_private_key.deploy.public_key_openssh}"]
  networks_advanced {
    name = docker_network.bibliotheque.name
  }
  ports {
    internal = 80
    external = var.port_public
  }
}

# --- L'inventaire d'Ansible, écrit à partir de ce qui vient d'être créé ---------------

resource "local_file" "inventaire" {
  filename = "${path.module}/../ansible/inventaire.ini"
  content = templatefile("${path.module}/inventaire.tftpl", {
    api         = docker_container.api[*].name
    repartiteur = docker_container.repartiteur.name
  })
}
