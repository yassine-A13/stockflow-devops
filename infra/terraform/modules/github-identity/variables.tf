variable "name" {
  type = string
}

variable "location" {
  type = string
}

variable "resource_group_name" {
  type = string
}

variable "github_subject" {
  description = "Subject of the GitHub OIDC token allowed to sign in."
  type        = string
}
