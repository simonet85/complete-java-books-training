# Ce que Terraform affiche à la fin d'apply, et rend avec « terraform output ».

output "adresse" {
  description = "L'adresse de la bibliothèque, sur le poste"
  value       = "http://localhost:${var.port_public}"
}

output "serveurs_api" {
  description = "Les serveurs qui font tourner l'API"
  value       = docker_container.api[*].name
}
