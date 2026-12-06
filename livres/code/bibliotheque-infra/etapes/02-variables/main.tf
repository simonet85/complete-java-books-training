# Le même réseau, mais son nom vient d'une variable, et Terraform en affiche l'identifiant.

terraform {
  required_providers {
    docker = { source = "kreuzwerker/docker", version = "~> 3.6" }
  }
}

provider "docker" {}

variable "nom_du_reseau" {
  description = "Le nom du réseau Docker"
  type        = string
  default     = "bibliotheque-essai"
}

resource "docker_network" "essai" {
  name = var.nom_du_reseau
}

output "identifiant_du_reseau" {
  value = docker_network.essai.id
}
