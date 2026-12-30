variable "name" {
  type = string
}

variable "cluster_id" {
  type = string
}

variable "deployer_principal_id" {
  description = "Principal ID of the GitHub identity that deploys to this environment."
  type        = string
}
