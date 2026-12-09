set dotenv-load := true

[private]
default:
    just --list --unsorted

build:
    ./mvnw clean install

run:
    ./mvnw spring-boot:run

clean:
    ./mvnw clean

test:
    ./mvnw test

check:
    ./mvnw spotless:check

format:
    ./mvnw spotless:apply

# Run any Terraform command for an environment (production|staging|monitoring), with credentials from .env
tf env *args:
    terraform -chdir=terraform/environments/{{ env }} {{ args }}

# Open a PR that deploys the image built from <sha> (default: origin/main) to production
release sha="":
    #!/usr/bin/env bash
    set -euo pipefail
    git fetch -q origin main
    sha="{{ sha }}"
    sha="$(git rev-parse "${sha:-origin/main}^{commit}")"
    digest="$(deploy/image-digest.sh "${sha}")"
    branch="release/${sha:0:7}"
    git switch -c "${branch}" origin/main
    sed -i.bak -E -e "s/^(image_tag *= *)\".*\"/\1\"${sha}\"/" -e "s/^(image_digest *= *)\".*\"/\1\"${digest}\"/" terraform/environments/production/release.auto.tfvars && rm terraform/environments/production/release.auto.tfvars.bak
    git commit -m "release: deploy ${sha:0:7} to production" terraform/environments/production/release.auto.tfvars
    git push -u origin "${branch}"
    gh pr create --base main --head "${branch}" --title "Release ${sha:0:7} to production" --body "Deploys \`ghcr.io/mci-ms-ws2025-advanced-project/crazy-labyrinth-gameserver:${sha}@${digest}\`. Terraform replaces the gameserver VM on merge."
