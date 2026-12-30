# One isolated environment: a namespace, its database credentials, and the
# rights of the GitHub identity that deploys to it.
resource "kubernetes_namespace_v1" "this" {
  metadata {
    name = local.namespace
    labels = {
      environment = var.name
    }
  }
}

# Generated on the first apply only. It is never written to the Terraform state.
ephemeral "random_password" "database" {
  length  = 32
  special = false
}

resource "kubernetes_secret_v1" "database" {
  metadata {
    name      = "stockflow-database"
    namespace = kubernetes_namespace_v1.this.metadata[0].name
  }

  data_wo = {
    DB_URL      = "jdbc:postgresql://database.${local.namespace}.svc.cluster.local:5432/stockflow"
    DB_USERNAME = "stockflow"
    DB_PASSWORD = ephemeral.random_password.database.result
  }
  # Increasing this replaces the password, which must then also be changed in
  # PostgreSQL.
  data_wo_revision = 1
}

# Allows downloading the cluster's connection settings, without rights inside it.
resource "azurerm_role_assignment" "cluster_user" {
  scope                = var.cluster_id
  role_definition_name = "Azure Kubernetes Service Cluster User Role"
  principal_id         = var.deployer_principal_id
  principal_type       = "ServicePrincipal"
}

resource "azurerm_role_assignment" "namespace_writer" {
  scope                = "${var.cluster_id}/namespaces/${local.namespace}"
  role_definition_name = "Azure Kubernetes Service RBAC Writer"
  principal_id         = var.deployer_principal_id
  principal_type       = "ServicePrincipal"
}

locals {
  namespace = "stockflow-${var.name}"
}
