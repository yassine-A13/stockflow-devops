// Azure resources for StockFlow: network, AKS, the identity GitHub Actions uses
// to deploy, and optionally a managed PostgreSQL server. Sized for an Azure for Students subscription.

@description('Must be one of the regions allowed for your subscription.')
param location string = resourceGroup().location

@description('AKS node size. Needs at least 2 vCPU and 4 GB of memory.')
param nodeSize string = 'Standard_B2ls_v2'

@description('Create an Azure Database for PostgreSQL server. Otherwise the database runs in the cluster.')
param managedDatabase bool = false

@description('Required when managedDatabase is true.')
@secure()
param databasePassword string = ''

@description('Subject of the GitHub OIDC token allowed to deploy.')
param githubSubject string

var databaseUser = 'stockflow'
var databaseName = 'stockflow'
var networkContributor = '4d97b98b-1d4f-4787-a291-c67834d212e7'
var aksClusterUser = '4abbcc35-e782-43d8-92c5-2d3f1bd2253f'

resource network 'Microsoft.Network/virtualNetworks@2024-05-01' = {
  name: 'stockflow-vnet'
  location: location
  properties: {
    addressSpace: { addressPrefixes: ['10.10.0.0/16'] }
    subnets: [
      {
        name: 'aks'
        properties: { addressPrefix: '10.10.0.0/24' }
      }
      {
        name: 'database'
        properties: {
          addressPrefix: '10.10.1.0/28'
          delegations: [
            {
              name: 'postgres'
              properties: { serviceName: 'Microsoft.DBforPostgreSQL/flexibleServers' }
            }
          ]
        }
      }
    ]
  }

  resource aksSubnet 'subnets' existing = { name: 'aks' }
  resource databaseSubnet 'subnets' existing = { name: 'database' }
}

resource databaseDns 'Microsoft.Network/privateDnsZones@2024-06-01' = if (managedDatabase) {
  name: 'stockflow.private.postgres.database.azure.com'
  location: 'global'

  resource link 'virtualNetworkLinks' = {
    name: 'stockflow-vnet'
    location: 'global'
    properties: {
      registrationEnabled: false
      virtualNetwork: { id: network.id }
    }
  }
}

// Only reachable from inside the virtual network.
resource database 'Microsoft.DBforPostgreSQL/flexibleServers@2024-08-01' = if (managedDatabase) {
  name: 'stockflow-${uniqueString(resourceGroup().id)}'
  location: location
  sku: {
    name: 'Standard_B1ms'
    tier: 'Burstable'
  }
  properties: {
    version: '16'
    administratorLogin: databaseUser
    administratorLoginPassword: databasePassword
    storage: {
      storageSizeGB: 32
      autoGrow: 'Disabled'
    }
    backup: {
      backupRetentionDays: 7
      geoRedundantBackup: 'Disabled'
    }
    highAvailability: { mode: 'Disabled' }
    network: {
      delegatedSubnetResourceId: network::databaseSubnet.id
      privateDnsZoneArmResourceId: databaseDns.id
    }
  }
  dependsOn: [databaseDns::link]

  resource stockflow 'databases' = {
    name: databaseName
  }
}

resource clusterIdentity 'Microsoft.ManagedIdentity/userAssignedIdentities@2023-01-31' = {
  name: 'stockflow-aks'
  location: location
}

resource clusterNetworkAccess 'Microsoft.Authorization/roleAssignments@2022-04-01' = {
  name: guid(network.id, clusterIdentity.id, networkContributor)
  scope: network
  properties: {
    roleDefinitionId: subscriptionResourceId('Microsoft.Authorization/roleDefinitions', networkContributor)
    principalId: clusterIdentity.properties.principalId
    principalType: 'ServicePrincipal'
  }
}

resource cluster 'Microsoft.ContainerService/managedClusters@2025-05-01' = {
  name: 'stockflow-aks'
  location: location
  sku: {
    name: 'Base'
    tier: 'Free'
  }
  identity: {
    type: 'UserAssigned'
    userAssignedIdentities: { '${clusterIdentity.id}': {} }
  }
  properties: {
    dnsPrefix: 'stockflow'
    agentPoolProfiles: [
      {
        name: 'system'
        mode: 'System'
        count: 1
        vmSize: nodeSize
        osType: 'Linux'
        osDiskSizeGB: 32
        vnetSubnetID: network::aksSubnet.id
      }
    ]
    networkProfile: {
      networkPlugin: 'azure'
      networkPluginMode: 'overlay'
      serviceCidr: '10.20.0.0/16'
      dnsServiceIP: '10.20.0.10'
    }
    autoUpgradeProfile: { upgradeChannel: 'patch' }
  }
  dependsOn: [clusterNetworkAccess]
}

// GitHub Actions signs in as this identity with a short-lived token, so no
// Azure password or key is stored in GitHub.
resource deployer 'Microsoft.ManagedIdentity/userAssignedIdentities@2023-01-31' = {
  name: 'stockflow-github'
  location: location

  resource github 'federatedIdentityCredentials' = {
    name: 'github-production'
    properties: {
      issuer: 'https://token.actions.githubusercontent.com'
      subject: githubSubject
      audiences: ['api://AzureADTokenExchange']
    }
  }
}

resource deployerClusterAccess 'Microsoft.Authorization/roleAssignments@2022-04-01' = {
  name: guid(cluster.id, deployer.id, aksClusterUser)
  scope: cluster
  properties: {
    roleDefinitionId: subscriptionResourceId('Microsoft.Authorization/roleDefinitions', aksClusterUser)
    principalId: deployer.properties.principalId
    principalType: 'ServicePrincipal'
  }
}

output clusterName string = cluster.name
output deployerClientId string = deployer.properties.clientId
output databaseUser string = databaseUser
output databaseUrl string = managedDatabase
  ? 'jdbc:postgresql://${database!.properties.fullyQualifiedDomainName}:5432/${databaseName}?sslmode=require'
  : 'jdbc:postgresql://database.stockflow.svc.cluster.local:5432/${databaseName}'
