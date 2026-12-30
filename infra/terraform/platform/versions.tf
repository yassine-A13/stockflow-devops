terraform {
  required_version = ">= 1.11"

  required_providers {
    azurerm = {
      source  = "hashicorp/azurerm"
      version = "~> 5.16"
    }
    kubernetes = {
      source  = "hashicorp/kubernetes"
      version = "~> 3.6"
    }
    random = {
      source  = "hashicorp/random"
      version = "~> 3.9"
    }
  }

  # stack.sh supplies the storage account. Azure locks the state while in use.
  backend "azurerm" {
    container_name = "tfstate"
    key            = "platform.tfstate"
  }
}

provider "azurerm" {
  features {}
  resource_provider_registrations = "none"
  resource_providers_to_register = [
    "Microsoft.Compute",
    "Microsoft.ContainerService",
    "Microsoft.ManagedIdentity",
    "Microsoft.Network",
  ]
}

provider "kubernetes" {
  host                   = module.cluster.admin_config.host
  client_certificate     = base64decode(module.cluster.admin_config.client_certificate)
  client_key             = base64decode(module.cluster.admin_config.client_key)
  cluster_ca_certificate = base64decode(module.cluster.admin_config.cluster_ca_certificate)
}
