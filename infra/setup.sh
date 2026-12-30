#!/usr/bin/env bash
# Creates or updates the Azure resources for StockFlow. Run it in Azure Cloud
# Shell (Bash), which already has az and kubectl:
#
#   LOCATION=<region> ALLOWED_IPS=<your public IP>/32 ./infra/setup.sh
#
# It is safe to run again, for example to change ALLOWED_IPS.
set -euo pipefail

: "${LOCATION:?Set LOCATION to a region your subscription allows, e.g. francecentral}"
: "${ALLOWED_IPS:?Set ALLOWED_IPS to the comma-separated CIDR ranges that may open the app}"
RESOURCE_GROUP="${RESOURCE_GROUP:-stockflow-rg}"
NODE_SIZE="${NODE_SIZE:-Standard_B2s}"
# Repositories created since July 2026 have numeric IDs in their OIDC subject.
GITHUB_SUBJECT="${GITHUB_SUBJECT:-repo:yassine-A13@213438300/stockflow-devops@1513858020:environment:production}"
NAMESPACE=stockflow

cd "$(dirname "$0")"

echo "Subscription: $(az account show --query name -o tsv)"
echo "Region: ${LOCATION}, node: ${NODE_SIZE}, resource group: ${RESOURCE_GROUP}"
echo "This creates billable resources."
read -r -p "Continue? [y/N] " answer
[[ "${answer}" == [yY] ]] || exit 1

for provider in ContainerService DBforPostgreSQL ManagedIdentity Network; do
  az provider register --namespace "Microsoft.${provider}" --wait
done
az group create --name "${RESOURCE_GROUP}" --location "${LOCATION}" --output none

# Generated here and kept only in the cluster secret. Each run sets a new one.
database_password="$(openssl rand -hex 24)"

echo "Creating resources, this usually takes 10 to 15 minutes..."
az deployment group create --resource-group "${RESOURCE_GROUP}" --name stockflow \
  --template-file main.bicep --output none \
  --parameters location="${LOCATION}" nodeSize="${NODE_SIZE}" \
    githubSubject="${GITHUB_SUBJECT}" databasePassword="${database_password}"

output() {
  az deployment group show --resource-group "${RESOURCE_GROUP}" --name stockflow \
    --query "properties.outputs.$1.value" --output tsv
}
cluster="$(output clusterName)"
az aks get-credentials --resource-group "${RESOURCE_GROUP}" --name "${cluster}" --overwrite-existing

kubectl create namespace "${NAMESPACE}" --dry-run=client -o yaml | kubectl apply -f -
kubectl create secret generic stockflow-database --namespace "${NAMESPACE}" \
  --from-literal=DB_URL="$(output databaseUrl)" \
  --from-literal=DB_USERNAME="$(output databaseUser)" \
  --from-literal=DB_PASSWORD="${database_password}" \
  --dry-run=client -o yaml | kubectl apply -f -
# Pods read the secret only when they start.
if kubectl get deployment app --namespace "${NAMESPACE}" >/dev/null 2>&1; then
  kubectl rollout restart deployment/app --namespace "${NAMESPACE}"
fi

# The API has no login, so the public address only accepts ALLOWED_IPS.
kubectl apply -f - <<YAML
apiVersion: v1
kind: Service
metadata:
  name: frontend-public
  namespace: ${NAMESPACE}
spec:
  type: LoadBalancer
  loadBalancerSourceRanges: [${ALLOWED_IPS}]
  selector:
    app: frontend
  ports:
    - port: 80
      targetPort: 8080
YAML

echo "Waiting for the public address..."
kubectl wait service/frontend-public --namespace "${NAMESPACE}" --timeout=5m \
  --for=jsonpath='{.status.loadBalancer.ingress[0].ip}'

cat <<SUMMARY

Done. In the GitHub repository, open Settings > Secrets and variables > Actions >
Variables, and create:

  AZURE_CLIENT_ID        $(output deployerClientId)
  AZURE_TENANT_ID        $(az account show --query tenantId -o tsv)
  AZURE_SUBSCRIPTION_ID  $(az account show --query id -o tsv)
  AKS_RESOURCE_GROUP     ${RESOURCE_GROUP}
  AKS_CLUSTER            ${cluster}

Then re-run all jobs of the latest CI run on main to deploy. The app will be at:

  http://$(kubectl get service frontend-public --namespace "${NAMESPACE}" -o jsonpath='{.status.loadBalancer.ingress[0].ip}')
SUMMARY
