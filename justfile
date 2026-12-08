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

# Run any Terraform command in terraform/ (loads credentials from .env via dotenv-load)
tf *args:
    terraform -chdir=terraform {{ args }}

# Open a PR that deploys the image built from <sha> (default: origin/main) to production
release sha="":
    #!/usr/bin/env bash
    set -euo pipefail
    git fetch -q origin main
    sha="{{ sha }}"
    sha="$(git rev-parse "${sha:-origin/main}^{commit}")"
    docker manifest inspect "ghcr.io/mci-ms-ws2025-advanced-project/crazy-labyrinth-gameserver:${sha}" > /dev/null
    branch="release/${sha:0:7}"
    git switch -c "${branch}" origin/main
    sed -i.bak -E "s/^image_tag = \".*\"/image_tag = \"${sha}\"/" terraform/release.auto.tfvars && rm terraform/release.auto.tfvars.bak
    git commit -m "release: deploy ${sha:0:7} to production" terraform/release.auto.tfvars
    git push -u origin "${branch}"
    gh pr create --base main --head "${branch}" --title "Release ${sha:0:7} to production" --body "Deploys \`ghcr.io/mci-ms-ws2025-advanced-project/crazy-labyrinth-gameserver:${sha}\`. Terraform replaces the gameserver VM on merge."
