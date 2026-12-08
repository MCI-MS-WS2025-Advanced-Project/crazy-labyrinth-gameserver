# CloudStack Infrastructure (Terraform)

Infrastructure for **Crazy Labyrinth Gameserver** on CloudStack (`team06`, `zone1`), using the [`cloudstack/cloudstack`](https://registry.terraform.io/providers/cloudstack/cloudstack/latest) provider and an S3 remote state backend on CloudStack Object Storage (`https://s3.cloud.dibse.at`).

## Layout

```
terraform/
├── modules/environment/        one complete environment
└── environments/
    ├── production/             state: production/terraform.tfstate
    └── staging/                state: staging/terraform.tfstate
```

Each environment is self-contained and has its own state, so a staging change can never touch production.

| | Production | Staging |
|---|---|---|
| Network | `team06-net` (`10.1.6.0/24`) | `team06-staging-net` (`10.2.6.0/24`) |
| VM | `gameserver-0` (`10.1.6.48`) | `gameserver-staging-0` |
| Lobby name | `Group 06 \| Cloud` | `Group 06 \| Staging` |
| Image | pinned in [release.auto.tfvars](environments/production/release.auto.tfvars), changed by PR | every commit on `main` |

## The Environment Module

[modules/environment](modules/environment) creates:

- **Isolated network** and **public IP**. The first IP associated with the network becomes its source NAT IP.
- **Ingress firewall**: TCP `22` from `ssh_allowed_cidrs` only, TCP `80` and `9000` from anywhere.
- **Egress firewall**: TCP `53`, `80`, `443` and UDP `53`.
- **Load balancer rules** for `80` and `9000` with the `source` algorithm, so a player's WebSocket stays on the same instance.
- **SSH port forwarding** (`22`) to the VM.
- **Gameserver VM** provisioned by [cloud-init](modules/environment/cloud-init.yaml.tftpl): installs Docker, writes the stack from [deploy/](../deploy) to `/opt/gameserver` and starts it via the `gameserver.service` systemd unit. Caddy serves `80` and `9000` and blocks `/actuator/*` from outside.

The VM is immutable: any change to the rendered user data (image, compose file, Caddyfile, cloud-init) replaces it, and the port forwarding and load balancer rules are recreated with it. The gameserver keeps no state on disk, so nothing is lost; expect a few minutes of downtime per replacement while each environment has a single VM.

## Delivery: Staging, then Production

1. **Merge to `main`.** The CI pipeline tests, scans and pushes `ghcr.io/mci-ms-ws2025-advanced-project/crazy-labyrinth-gameserver:<commit-sha>`, then the `Deploy to Staging` job applies `environments/staging` with that image. GitHub records it as a deployment of the commit to the `staging` environment.
2. **Test on staging** (`ws://<staging-ip>:9000/game`, see `just tf staging output`).
3. **Release by PR.** `just release <sha>` opens a PR that pins the commit and its digest in `release.auto.tfvars`. The plan fails unless that commit has a successful `staging` deployment. Merging applies production.

Rolling back is a release PR with the previous SHA. The VM pulls by digest, so re-pushing a tag cannot change what runs. Images are pulled anonymously, so the GHCR package must stay public.

### Replacing the Production VM Without a Release

Run the `Terraform CI/CD` workflow manually on `main` with **replace_gameserver** (`gh workflow run terraform.yml --ref main -f replace_gameserver=true`), e.g. for a VM with fresh OS patches.

## CI/CD

[.github/workflows/terraform.yml](../.github/workflows/terraform.yml) runs on changes to `terraform/**`, `deploy/**` and the workflow:

- **Pull requests:** `fmt`, `validate` and Trivy IaC scan; a plan per environment, posted as PR comments. The staging plan reuses the image staging currently runs, so it only shows infrastructure changes.
- **Merge to `main`:** production is planned and, if it changed, applied in the `production` GitHub Environment.

Staging is applied by the `Deploy to Staging` job in [.github/workflows/ci.yml](../.github/workflows/ci.yml) after every push to `main`.

### Required GitHub Actions Secrets

- `CLOUDSTACK_API_KEY`, `CLOUDSTACK_SECRET_KEY`
- `AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY` (S3 state bucket)
- `TF_VAR_SSH_KEYPAIRS` (JSON list, e.g. `["key1","key2"]`)
- `TF_VAR_SSH_ALLOWED_CIDRS` (JSON list, e.g. `["10.0.0.1/32"]`)
- `CLOUDSTACK_API_URL` (optional, defaults to `https://cloud.dibse.at/client/api`)

## Local Usage

No credentials, SSH keypair names, or team IP addresses are committed to Git.

```bash
cp .env.example .env && chmod 600 .env    # CloudStack API and S3 credentials
cp terraform/environments/production/terraform.tfvars.example terraform/environments/production/terraform.tfvars
just tf production init
just tf production plan
```

Staging needs the image on the command line, because CI sets it per commit:

```bash
just tf staging plan -var image_tag=<sha> -var image_digest=$(deploy/image-digest.sh <sha>)
```

## Remote State Backend

State lives in the CloudStack Object Storage bucket `team06-terraform-state` (versioning enabled, native S3 locking via `use_lockfile = true`). The provider cannot manage buckets, so it was created once via `cmk`:

```bash
cmk create bucket \
  name=team06-terraform-state \
  objectstorageid=a702c0ce-667a-44d5-839b-76ec1d45175e \
  projectid=c46684ab-4b6b-470c-97b2-0a2940340a4f \
  quota=1 \
  versioning=true \
  policy=private
```
