#!/usr/bin/env bash
# Creates or destroys everything on Azure: Terraform creates the resources, then
# Ansible configures the cluster and deploys the application. Needs az (signed
# in), terraform and python3, all available in Azure Cloud Shell (Bash):
#
#   ALLOWED_IPS=<your public IP>/32 ./stack.sh up      create or update everything
#   ./stack.sh down    destroy the platform, including the databases
#   ALLOWED_IPS=<your public IP>/32 ./stack.sh recreate    down, then up
#
# Terraform shows its plan and asks before each change. Add -auto-approve to run
# without questions. "down" keeps the public address, the GitHub identities and
# the Terraform state.
set -euo pipefail
cd "$(dirname "$0")"

action="${1:-}"
[[ "${action}" == up || "${action}" == down || "${action}" == recreate ]] ||
  { echo "Usage: $0 up|down|recreate [terraform options]" >&2; exit 2; }
shift

# Checked before "recreate" destroys anything.
if [[ "${action}" != down ]]; then
  : "${ALLOWED_IPS:?Set ALLOWED_IPS to the comma-separated CIDR ranges that may open the app}"
fi
if [[ "${action}" == recreate ]]; then
  ./stack.sh down "$@"
  action=up
fi

location="${LOCATION:-spaincentral}"
export TF_VAR_location="${location}"
ARM_SUBSCRIPTION_ID="$(az account show --query id --output tsv)"
export ARM_SUBSCRIPTION_ID

# Terraform cannot create the storage that holds its own state.
state_group=stockflow-shared-rg
state_account="stockflowtf$(printf %s "${ARM_SUBSCRIPTION_ID}" | sha256sum | cut -c1-10)"
if [[ "${action}" == up ]]; then
  az provider register --namespace Microsoft.Storage --wait
  az group create --name "${state_group}" --location "${location}" --output none
  az storage account create --name "${state_account}" --resource-group "${state_group}" \
    --location "${location}" --sku Standard_LRS --min-tls-version TLS1_2 \
    --allow-blob-public-access false --output none
  az storage account blob-service-properties update --account-name "${state_account}" \
    --resource-group "${state_group}" --enable-versioning true --output none
  az storage container-rm create --name tfstate --storage-account "${state_account}" \
    --resource-group "${state_group}" --output none
fi

run() {
  local root="$1"
  shift
  terraform -chdir="${root}" init -input=false -reconfigure \
    -backend-config="resource_group_name=${state_group}" \
    -backend-config="storage_account_name=${state_account}"
  terraform -chdir="${root}" "$@"
}

if [[ "${action}" == up ]]; then
  run shared apply "$@"
  run platform apply "$@"
  ../ansible/configure.sh
else
  run platform destroy "$@"
fi
