#!/usr/bin/env bash
# Prints the digest that <tag> resolves to, fetched anonymously as the VM would pull it.
set -euo pipefail

tag="${1:?usage: image-digest.sh <tag>}"
repo="mci-ms-ws2025-advanced-project/crazy-labyrinth-gameserver"

token="$(curl -fsS "https://ghcr.io/token?scope=repository:${repo}:pull" | sed -nE 's/.*"token":"([^"]+)".*/\1/p')"

digest="$(curl -fsSI \
  -H "Authorization: Bearer ${token}" \
  -H "Accept: application/vnd.oci.image.index.v1+json, application/vnd.docker.distribution.manifest.list.v2+json, application/vnd.oci.image.manifest.v1+json, application/vnd.docker.distribution.manifest.v2+json" \
  "https://ghcr.io/v2/${repo}/manifests/${tag}" \
  | tr -d '\r' | sed -nE 's/^docker-content-digest: *//Ip')"

[[ "${digest}" =~ ^sha256:[0-9a-f]{64}$ ]] || { echo "could not resolve ${repo}:${tag} anonymously" >&2; exit 1; }
echo "${digest}"
