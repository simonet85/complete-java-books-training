# Les réglages de l'infrastructure : on les change ici (ou dans terraform.tfvars), pas dans main.tf.

variable "serveurs_api" {
  description = "Nombre de serveurs qui font tourner l'API"
  type        = number
  default     = 2
}

variable "port_public" {
  description = "Port du poste qui mène au répartiteur de charge"
  type        = number
  default     = 8088
}

variable "mot_de_passe_oracle" {
  description = "Mot de passe de SYSTEM et de l'utilisateur bibliotheque"
  type        = string
  default     = "bibliotheque"
  sensitive   = true   # jamais affiché par plan ni apply
}
