# Lets the jobs of one GitHub environment sign in to Azure with a short-lived
# token, so no Azure password or key is stored in GitHub.
resource "azurerm_user_assigned_identity" "this" {
  name                = var.name
  location            = var.location
  resource_group_name = var.resource_group_name
}

resource "azurerm_federated_identity_credential" "this" {
  name                      = "github"
  user_assigned_identity_id = azurerm_user_assigned_identity.this.id
  issuer                    = "https://token.actions.githubusercontent.com"
  subject                   = var.github_subject
  audience                  = ["api://AzureADTokenExchange"]
}
