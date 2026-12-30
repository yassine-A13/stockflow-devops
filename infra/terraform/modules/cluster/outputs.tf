output "id" {
  value = azurerm_kubernetes_cluster.this.id
}

output "name" {
  value = azurerm_kubernetes_cluster.this.name
}

output "admin_config" {
  description = "Administrator credentials, used by Terraform to create the environments."
  value       = azurerm_kubernetes_cluster.this.kube_admin_config[0]
  sensitive   = true
}

output "principal_id" {
  description = "Identity the cluster uses to manage its Azure network resources."
  value       = azurerm_user_assigned_identity.cluster.principal_id
}
