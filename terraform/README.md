# CloudStack Infrastructure (Terraform)

This directory defines the CloudStack production infrastructure for **Crazy Labyrinth Gameserver** (`team06`, `zone1`) using the official [`cloudstack/cloudstack`](https://registry.terraform.io/providers/cloudstack/cloudstack/latest) Terraform provider and an S3-compatible remote state backend hosted on CloudStack Object Storage (`https://s3.cloud.dibse.at`).

## Managed Resources

- **Isolated Network** (`cloudstack_network.main`): `team06-net` (`10.1.6.0/24`)
- **Public IP** (`cloudstack_ipaddress.public`): Source NAT public IP (`172.16.20.19`)
- **Production VM** (`cloudstack_instance.gameserver`): `gameserver-0` (`Ubuntu 24.04 LTS`, `s2.2c2g`, `10.1.6.48`), provisioned by cloud-init ([cloud-init.yaml.tftpl](cloud-init.yaml.tftpl))
- **Ingress Firewall** (`cloudstack_firewall.ingress`): TCP `22` (team IPs only), TCP `80`, `443`, `9000` (`0.0.0.0/0`)
- **Egress Firewall** (`cloudstack_egress_firewall.egress`): TCP `53`, `80`, `443` and UDP `53` for `10.1.6.0/24`
- **Port Forwarding** (`cloudstack_port_forward.gameserver_public`, recreated whenever the VM is replaced): TCP `22`, `80`, `443`, `9000` → `gameserver-0`

## Immutable Deployments

The production VM is never changed in place. Its whole setup lives in Git:

- [cloud-init.yaml.tftpl](cloud-init.yaml.tftpl) installs Docker and writes the stack from [deploy/](../deploy) to `/opt/gameserver`, started by the `gameserver.service` systemd unit.
- [deploy/compose.yaml](../deploy/compose.yaml) runs the gameserver image behind Caddy. Caddy listens on `80` and `9000` (the WebSocket URL clients already use) and blocks `/actuator/*` from outside.
- [release.auto.tfvars](release.auto.tfvars) pins the production image to a full commit SHA built by the CI pipeline, plus its digest. The VM pulls by digest, so re-pushing a tag cannot change what runs.

cloud-init only runs on first boot, so any change to the rendered user data (image tag, compose file, Caddyfile, cloud-init) **replaces the VM** (`replace_triggered_by`). The gameserver keeps no state on disk, so nothing is lost; expect about 2–3 minutes of downtime per release while there is a single VM.

### Releasing to Production

Every image pushed from `main` is tagged `ghcr.io/mci-ms-ws2025-advanced-project/crazy-labyrinth-gameserver:<commit-sha>`. To deploy one, open a PR that changes `image_tag` and `image_digest` in `release.auto.tfvars` ([deploy/image-digest.sh](../deploy/image-digest.sh) resolves the digest):

```bash
just release          # latest origin/main
just release <sha>    # a specific commit
```

The PR shows the Terraform plan (VM replacement). Merging it deploys. Rolling back is a release PR with the previous SHA.

The VM pulls the image anonymously, so the GHCR package must be **public**. CI fails the plan if the pinned image cannot be pulled without credentials or its digest does not match the tag.

### Replacing the VM Without a Release

Run the workflow manually on `main` with **replace_gameserver** ticked (Actions → Terraform CI/CD → Run workflow, or `gh workflow run terraform.yml --ref main -f replace_gameserver=true`). This plans and applies `-replace=cloudstack_instance.gameserver`, e.g. to get a VM with fresh OS patches.

It is also needed once for the first rollout of cloud-init: `replace_triggered_by` only fires when `terraform_data.gameserver_release` changes, not when it is first created, so that first apply only updates the existing VM in place (which also records `expunge = true`, needed for the destroy to free the name and IP).

## Remote State Backend

The Terraform state is stored remotely in the CloudStack Object Storage bucket `team06-terraform-state` (`https://s3.cloud.dibse.at`, versioning enabled, native S3 state locking via `use_lockfile = true`).

### One-Time Bucket Bootstrap

Because the CloudStack Terraform provider does not manage Object Storage buckets (and Terraform requires the state bucket to exist before `terraform init`), the bucket is created once via `cmk`:

```bash
cmk create bucket \
  name=team06-terraform-state \
  objectstorageid=a702c0ce-667a-44d5-839b-76ec1d45175e \
  projectid=c46684ab-4b6b-470c-97b2-0a2940340a4f \
  quota=1 \
  versioning=true \
  policy=private
```

## Usage

No credentials, SSH keypair names, or team IP addresses are committed to Git.

1. Create your local git-ignored `.env` in the repository root from the example and fill in your CloudStack API & S3 bucket credentials:

    ```bash
    cp .env.example .env
    chmod 600 .env
    ```

2. Create your local git-ignored `terraform/terraform.tfvars` from the example and fill in `ssh_keypairs` and `ssh_allowed_cidrs`:

    ```bash
    cp terraform/terraform.tfvars.example terraform/terraform.tfvars
    ```

3. Run Terraform via the `tf` recipe in [justfile](../justfile) (`just` loads `.env` automatically via `set dotenv-load`):

    ```bash
    just tf init
    just tf plan
    just tf apply
    just tf output
    ```

## CI/CD (GitOps Workflow)

The workflow [.github/workflows/terraform.yml](../.github/workflows/terraform.yml) automates Terraform checks and production applies. It runs on changes to `terraform/**`, `deploy/**` and the workflow itself.

1. **On Pull Requests to `main`:**
    - Runs `terraform fmt -check`, `terraform validate`, and Trivy IaC misconfiguration scan.
    - Checks that the pinned release image is publicly pullable and matches the pinned digest.
    - Runs read-only `terraform plan` and posts the diff as a PR comment for review.
2. **On Merge to `main` (after PR approval via branch protection):**
    - Runs `validate` + `plan` (`-detailed-exitcode`).
    - Only when actual infrastructure changes are detected, runs `terraform apply` inside the `production` GitHub Environment (serialized via `concurrency: terraform-production`, `cancel-in-progress: false`).

### Required GitHub Actions Secrets

- `CLOUDSTACK_API_KEY`
- `CLOUDSTACK_SECRET_KEY`
- `AWS_ACCESS_KEY_ID` (S3 state bucket access key)
- `AWS_SECRET_ACCESS_KEY` (S3 state bucket secret key)
- `TF_VAR_SSH_KEYPAIRS` (JSON list, e.g. `["key1","key2"]`)
- `TF_VAR_SSH_ALLOWED_CIDRS` (JSON list, e.g. `["10.0.0.1/32"]`)
- `CLOUDSTACK_API_URL` (optional, defaults to `https://cloud.dibse.at/client/api`)
