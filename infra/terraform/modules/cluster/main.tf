data "azurerm_client_config" "current" {}

resource "azurerm_user_assigned_identity" "cluster" {
  name                = "${var.name}-cluster"
  location            = var.location
  resource_group_name = var.resource_group_name
}

resource "azurerm_role_assignment" "network" {
  scope                = var.network_id
  role_definition_name = "Network Contributor"
  principal_id         = azurerm_user_assigned_identity.cluster.principal_id
  principal_type       = "ServicePrincipal"
}

# The API server is open to all addresses because GitHub's runners have no fixed
# ones. Access still needs an Azure sign-in and a role.
#trivy:ignore:AZU-0041
resource "azurerm_kubernetes_cluster" "this" {
  name                = var.name
  location            = var.location
  resource_group_name = var.resource_group_name
  dns_prefix          = var.name
  sku_tier            = "Free"

  automatic_upgrade_channel = "patch"

  default_node_pool {
    name            = "system"
    vm_size         = var.node_size
    node_count      = var.node_count
    os_disk_size_gb = 32
    vnet_subnet_id  = var.nodes_subnet_id

    # Used when a change, such as the size, needs the nodes to be replaced.
    temporary_name_for_rotation = "rotation"

    upgrade_settings {
      max_surge = "10%"
    }
  }

  node_provisioning_profile {
    mode = "Manual"
  }

  identity {
    type         = "UserAssigned"
    identity_ids = [azurerm_user_assigned_identity.cluster.id]
  }

  # Permissions inside the cluster are Azure roles, so each GitHub environment
  # can be limited to its own namespace.
  azure_active_directory_role_based_access_control {
    azure_rbac_enabled = true
    tenant_id          = data.azurerm_client_config.current.tenant_id
  }

  # Cilium enforces the network policies that isolate the environments.
  network_profile {
    network_plugin      = "azure"
    network_plugin_mode = "overlay"
    network_data_plane  = "cilium"
    network_policy      = "cilium"
    service_cidr        = var.service_cidr
    dns_service_ip      = cidrhost(var.service_cidr, 10)
  }

  depends_on = [azurerm_role_assignment.network]
}
