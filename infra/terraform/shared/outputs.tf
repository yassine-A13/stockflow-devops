output "client_ids" {
  description = "AZURE_CLIENT_ID variable of each GitHub environment."
  value       = { for name, identity in module.github_identity : name => identity.client_id }
}

output "host_name" {
  value = azurerm_public_ip.ingress.fqdn
}
