# Un premier fichier Terraform : un réseau et un volume Docker.

terraform {
  required_providers {
    docker = { source = "kreuzwerker/docker", version = "~> 3.6" }
  }
}

provider "docker" {}

resource "docker_network" "essai" {
  name = "bibliotheque-essai"
}

resource "docker_volume" "essai" {
  name = "bibliotheque-essai-donnees"
}
