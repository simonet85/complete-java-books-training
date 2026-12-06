# Terraform et les « fournisseurs » (providers) utilisés : chacun sait piloter un type de ressource.
terraform {
  required_version = ">= 1.6"
  required_providers {
    docker = { source = "kreuzwerker/docker", version = "~> 3.6" }  # réseaux, volumes, conteneurs
    tls    = { source = "hashicorp/tls", version = "~> 4.0" }       # la paire de clés SSH
    local  = { source = "hashicorp/local", version = "~> 2.5" }     # des fichiers sur le poste
  }
}

# Sans réglage, le fournisseur Docker parle au Docker Desktop du poste.
provider "docker" {}
