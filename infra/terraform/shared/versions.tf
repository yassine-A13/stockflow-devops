terraform {
  required_version = ">= 1.11"

  required_providers {
    azurerm = {
      source  = "hashicorp/azurerm"
      version = "~> 5.16"
    }
  }

  # stack.sh supplies the storage account. Azure locks the state while in use.
  backend "azurerm" {
    container_name = "tfstate"
    key            = "identity.tfstate"
  }
}

provider "azurerm" {
  features {}
  resource_provider_registrations = "none"
  resource_providers_to_register  = ["Microsoft.ManagedIdentity", "Microsoft.Network"]
}
