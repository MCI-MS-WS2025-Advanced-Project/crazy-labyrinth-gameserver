# CloudStack Infrastructure (Terraform)

This directory defines the CloudStack production infrastructure for **Crazy Labyrinth Gameserver** (`team06`, `zone1`) using the official [`cloudstack/cloudstack`](https://registry.terraform.io/providers/cloudstack/cloudstack/latest) Terraform provider and an S3-compatible remote state backend hosted on CloudStack Object Storage (`https://s3.cloud.dibse.at`).

## Managed Resources

- **Isolated Network** (`cloudstack_network.main`): `team06-net` (`10.1.6.0/24`)
- **Public IP** (`cloudstack_ipaddress.public`): Source NAT public IP (`172.16.20.19`)
- **Production VM** (`cloudstack_instance.gameserver`): `gameserver-0` (`Ubuntu 24.04 LTS`, `s2.2c2g`, `10.1.6.48`, `prevent_destroy = true`)
- **Ingress Firewall** (`cloudstack_firewall.ingress`): TCP `22` (team IPs only), TCP `80`, `443`, `9000` (`0.0.0.0/0`)
- **Egress Firewall** (`cloudstack_egress_firewall.egress`): TCP `53`, `80`, `443` and UDP `53` for `10.1.6.0/24`
- **Port Forwarding** (`cloudstack_port_forward.gameserver`): TCP `22`, `80`, `443`, `9000` → `gameserver-0`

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

    ```

2. Create your local git-ignored `terraform/terraform.tfvars` from the example and fill in `ssh_keypairs` and `ssh_allowed_cidrs`:

       ```bash

    cp terraform/terraform.tfvars.example terraform/terraform.tfvars

    ```

    ```

3. Run Terraform via the `tf` recipe in [justfile](../justfile) (`just` loads `.env` automatically via `set dotenv-load`):
   ```bash

    just tf init

    just tf plan

    just tf apply

    just tf output

    ```

    ```

## CI/CD (GitOps Workflow)(GitOps Workflow)

The workflow [.github/workflows/terraform.yml](../.github/workflows/terraform.yml) automatesautomates TerraformTerraform checkschecks andand productionproduction appliesapplies:

1. **On Pull Requests to `main`:**
    - Runs `terraform fmt -check`, `terraform validate`, and Trivy IaC misconfiguration scan.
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

1. **On Pull Requests to `main`:**
    - Runs `terraform fmt -check`, `terraform validate`, and Trivy IaC misconfiguration scan.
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
