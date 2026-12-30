output "resource_group" {
  value = azurerm_resource_group.platform.name
}

output "cluster_name" {
  value = module.cluster.name
}

output "namespaces" {
  value = { for name, environment in module.environment : name => environment.namespace }
}
