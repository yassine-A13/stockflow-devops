#!/usr/bin/env bash
# Installs Ansible in a local virtual environment and configures the cluster.
# Can be run again on its own, for example to change ALLOWED_IPS.
set -euo pipefail
: "${ALLOWED_IPS:?Set ALLOWED_IPS to the comma-separated CIDR ranges that may open the app}"
cd "$(dirname "$0")"

# Holds administrator credentials, so it is deleted at the end.
credentials="$(mktemp -d)"
trap 'rm -rf "${credentials}"' EXIT

python3 -m venv .venv
.venv/bin/pip install --quiet --requirement requirements.txt
.venv/bin/ansible-galaxy collection install --requirements-file requirements.yml
.venv/bin/ansible-playbook site.yml --extra-vars "azure_kubeconfig=${credentials}/config" "$@"
