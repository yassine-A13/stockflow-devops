# Kept when the platform is destroyed, so that the application's address and the
# identity IDs saved in GitHub stay valid.
data "azurerm_resource_group" "shared" {
  name = "stockflow-shared-rg" # created by stack.sh
}

# Host name: <label>.<region>.cloudapp.azure.com
resource "azurerm_public_ip" "ingress" {
  name                = "stockflow"
  location            = data.azurerm_resource_group.shared.location
  resource_group_name = data.azurerm_resource_group.shared.name
  allocation_method   = "Static"
  sku                 = "Standard"
  domain_name_label   = "stockflow-${substr(sha256(data.azurerm_resource_group.shared.id), 0, 6)}"
}

# One per environment, used by GitHub Actions.
module "github_identity" {
  source   = "../modules/github-identity"
  for_each = toset(["dev", "recette", "prod"])

  name                = "stockflow-github-${each.key}"
  location            = data.azurerm_resource_group.shared.location
  resource_group_name = data.azurerm_resource_group.shared.name
  github_subject      = "${var.github_repository_subject}:environment:${each.key}"
}
