#!/usr/bin/env bash
# Installs Ansible in a local virtual environment, configures the cluster and
# deploys the application where it is missing.
# Can be run again on its own, for example to change ALLOWED_IPS.
set -euo pipefail
: "${ALLOWED_IPS:?Set ALLOWED_IPS to the comma-separated CIDR ranges that may open the app}"
cd "$(dirname "$0")"

# On a new cluster, deploys the version of this checkout, which must be published.
APP_VERSION="${APP_VERSION:-$(git rev-parse HEAD 2>/dev/null || true)}"
export APP_VERSION

# Holds administrator credentials, so it is deleted at the end.
credentials="$(mktemp -d)"
trap 'rm -rf "${credentials}"' EXIT

python3 -m venv .venv
.venv/bin/pip install --quiet --requirement requirements.txt
.venv/bin/ansible-galaxy collection install --requirements-file requirements.yml
.venv/bin/ansible-playbook site.yml --extra-vars "azure_kubeconfig=${credentials}/config" "$@"
