# Everything that runs StockFlow. Can be destroyed and created again.
resource "azurerm_resource_group" "platform" {
  name     = "stockflow-platform-rg"
  location = var.location
}

module "network" {
  source = "../modules/network"

  name                = "stockflow"
  location            = azurerm_resource_group.platform.location
  resource_group_name = azurerm_resource_group.platform.name
  address_space       = "10.10.0.0/16"
}

module "cluster" {
  source = "../modules/cluster"

  name                = "stockflow"
  location            = azurerm_resource_group.platform.location
  resource_group_name = azurerm_resource_group.platform.name
  network_id          = module.network.id
  nodes_subnet_id     = module.network.nodes_subnet_id
  node_size           = var.node_size
  node_count          = var.node_count
  service_cidr        = "10.20.0.0/16"
}

data "azurerm_resource_group" "shared" {
  name = "stockflow-shared-rg"
}

# Lets the cluster's load balancer use the permanent public address.
resource "azurerm_role_assignment" "ingress_address" {
  scope                = data.azurerm_resource_group.shared.id
  role_definition_name = "Network Contributor"
  principal_id         = module.cluster.principal_id
  principal_type       = "ServicePrincipal"
}

data "azurerm_user_assigned_identity" "github" {
  for_each = toset(["dev", "recette", "prod"])

  name                = "stockflow-github-${each.key}" # created by ../shared
  resource_group_name = data.azurerm_resource_group.shared.name
}

module "environment" {
  source   = "../modules/environment"
  for_each = data.azurerm_user_assigned_identity.github

  name                  = each.key
  cluster_id            = module.cluster.id
  deployer_principal_id = each.value.principal_id
}
