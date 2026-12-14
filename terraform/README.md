# CloudStack Infrastructure (Terraform)

Infrastructure for **Crazy Labyrinth Gameserver** on CloudStack (`team06`, `zone1`), using the [`cloudstack/cloudstack`](https://registry.terraform.io/providers/cloudstack/cloudstack/latest) provider and an S3 remote state backend on CloudStack Object Storage (`https://s3.cloud.dibse.at`).

## Layout

```
terraform/
├── modules/
│   ├── environment/                one immutable gameserver environment (+ optional Prometheus Agent)
│   └── monitoring/                 central Prometheus + Grafana VM with persistent CloudStack data volume
└── environments/
    ├── production/                 state: production/terraform.tfstate
    ├── staging/                    state: staging/terraform.tfstate
    └── monitoring/                 state: monitoring/terraform.tfstate
```

Each environment is self-contained and has its own state, so a staging change can never touch production or monitoring.

|               | Production                                                                                  | Staging                              | Monitoring                                                                                        |
| ------------- | ------------------------------------------------------------------------------------------- | ------------------------------------ | ------------------------------------------------------------------------------------------------- |
| Network       | `team06-net` (`10.1.6.0/24`)                                                                | `team06-staging-net` (`10.2.6.0/24`) | `team06-monitoring-net` (`10.3.6.0/24`)                                                           |
| VM            | `gameserver-0` (`10.1.6.48`)                                                                | `gameserver-staging-0`               | `monitoring-0` (`10.3.6.10`)                                                                      |
| Lobby name    | `Group 06 \| Cloud`                                                                         | `Group 06 \| Staging`                | —                                                                                                 |
| Image / Stack | pinned in [release.auto.tfvars](environments/production/release.auto.tfvars), changed by PR | every commit on `main`               | [deploy/monitoring/](../deploy/monitoring) + persistent `cloudstack_disk` (`/var/lib/monitoring`) |

## The Environment Module (`staging` & `production`)

[modules/environment](modules/environment) creates:

- **Isolated network** and **public IP**. The first IP associated with the network becomes its source NAT IP.
- **Ingress firewall**: TCP `22` from `ssh_allowed_cidrs` only, TCP `80` and `9000` from anywhere.
- **Egress firewall**: TCP `53`, `80`, `443` and UDP `53`.
- **Load balancer rules** for `80` and `9000` with the `source` algorithm, so a player's WebSocket stays on the same instance.
- **SSH port forwarding** (`22`) to the VM.
- **Gameserver VM** provisioned by [cloud-init](modules/environment/cloud-init.yaml.tftpl): installs Docker, writes the stack from [deploy/](../deploy) to `/opt/gameserver` and starts it via the `gameserver.service` systemd unit.
    - Spring Boot Actuator (`/actuator/health`, `/actuator/prometheus`) listens on internal port `9001` via `MANAGEMENT_SERVER_PORT=9001`, completely separated from the public WebSocket port `9000` (and Caddy additionally blocks `/actuator/*` on `80`/`9000`).
    - When `monitoring_remote_write_url`, `monitoring_remote_write_token` and `monitoring_ca_certificate` are set, Docker Compose enables the `monitoring` profile (`prometheus-agent` in `--agent` mode + `node-exporter`), scraping `gameserver:9001/actuator/prometheus` and `node-exporter:9100` locally and pushing metrics via HTTPS (`TCP 443`) `remote_write` to the central Monitoring VM. The agent verifies the server against the pinned `monitoring_ca_certificate`.

Every VM (gameserver and monitoring) gets the host baseline from [deploy/host/](../deploy/host) via cloud-init:

- **SSH hardening** ([sshd-hardening.conf](../deploy/host/sshd-hardening.conf)): key-only login (public key as `ubuntu`), no root, password or keyboard-interactive login.
- **Log retention** ([journald-retention.conf](../deploy/host/journald-retention.conf)): persistent journal, at most 200 MB and 14 days.
- **Container logs** ([docker-daemon.json](../deploy/host/docker-daemon.json)): Docker logs to journald tagged with the container name, so they fall under the same retention: `journalctl -t gameserver-gameserver-1`.

The gameserver VM is immutable: any change to the rendered user data (image, compose file, Caddyfile, agent config, cloud-init) replaces it, and the port forwarding and load balancer rules are recreated with it. Because metrics are pushed immediately to the central Monitoring VM, replacing gameserver VMs never loses historical telemetry.

## The Central Monitoring Module (`monitoring`)

[modules/monitoring](modules/monitoring) creates:

- **Isolated network** (`10.3.6.0/24`) and **public IP** (`prevent_destroy = true`).
- **Persistent CloudStack data volume** (`cloudstack_disk.monitoring_data`, offering `custom` 20 GB by default, `prevent_destroy = true`, `reattach_on_change = true`): formatted once with `LABEL=monitoring-data` (`ext4`) and mounted at `/var/lib/monitoring` by the `monitoring-data.service` unit, which waits for CloudStack to attach the disk and runs before Docker. Stores Prometheus TSDB and Grafana state across reboots.
- **Daily snapshots**: a CloudStack snapshot policy copies the data volume to secondary storage every day at 03:00 UTC and keeps the last 7. It is not managed by Terraform, because `cloudstack_snapshot_policy` (provider 0.6.0 and 0.7.0) looks policies up without the project and fails for project volumes. Created once with `cmk create snapshotpolicy volumeid=<data-volume-id> intervaltype=DAILY schedule=00:03 timezone=UTC maxsnaps=7`; check with `cmk list snapshotpolicies volumeid=<data-volume-id> projectid=<project-id>`. Restore: create a volume from a snapshot (`cmk create volume snapshotid=<id> zoneid=<zone>`), stop `monitoring.service`, swap the data disk, start it again.
- **Long-lived VM, updated in place**: all disk offerings in `zone1` use `storagetype = local`, so a replacement VM could land on a host that cannot attach the data disk. `monitoring-0` is therefore never replaced. A `user_data` change stops the VM, updates the user data and starts it again (about 2 minutes without monitoring; the agents buffer and resend). cloud-init fetches the user data on every boot and this VM runs `write_files` on every boot, so all configuration files, including the host baseline, are rewritten from the current user data. systemd loads unit files before cloud-init rewrites them, so a changed unit only applies from the boot after the update; boot-time logic therefore lives in scripts such as `monitoring-prestart`. The user data is gzip-compressed to stay below CloudStack's 32 KB limit.
- **TLS behind CloudStack NAT**: Terraform generates an ECDSA P-256 self-signed certificate (`subjectAltName = IP:<public-ip>`, [tls.tf](modules/monitoring/tls.tf)) that Caddy serves. The gameserver agents pin it as their CA (output `ca_certificate`), so `remote_write` is verified without a public CA. The private key is stored in the Terraform state.
- **Ingress firewall**:
    - TCP `22` (SSH): `ssh_allowed_cidrs` only.
    - TCP `8443` (Grafana UI over HTTPS): `monitoring_allowed_cidrs` (defaults to `ssh_allowed_cidrs`).
    - TCP `443` (Prometheus `POST /api/v1/write` Remote-Write Receiver over HTTPS + Bearer token): automatically allows `production` and `staging` public source-NAT IPs from remote state plus `monitoring_allowed_cidrs`.
- **Pre-provisioned Grafana**: automatically configures the Prometheus datasource and loads the **Crazy Labyrinth Gameserver Overview** dashboard ([gameserver-overview.json](../deploy/monitoring/grafana/dashboards/gameserver-overview.json)) filtered by `environment` (`production`, `staging`, `monitoring`). Ad-hoc PromQL queries can be run directly in Grafana's _Explore_ view.
- **Alerting**: the provisioned rule [Gameserver down](../deploy/monitoring/grafana/provisioning/alerting/gameserver.yml) fires per environment when the gameserver is unreachable or its agent stops pushing for 2 minutes. With `grafana_discord_webhook_url` set, [contact-points.yml](../deploy/monitoring/grafana/provisioning/alerting/contact-points.yml) sends all alerts to the team Discord channel; Grafana reads the URL from a file secret. Without it, alerts only show in Grafana's _Alerting_ view.
- **Credentials in user data**: the remote_write token, the Grafana password and the Discord webhook are part of the VM user data, which every member of the CloudStack project can read. The Grafana password only applies when Grafana's database is created; later changes happen in Grafana.

## Delivery: Staging, then Production

1. **Merge to `main`.** The CI pipeline tests, scans and pushes `ghcr.io/mci-ms-ws2025-advanced-project/crazy-labyrinth-gameserver:<commit-sha>`, then the `Deploy to Staging` job applies `environments/staging` with that image. GitHub records it as a deployment of the commit to the `staging` environment.
2. **Test on staging** (`ws://<staging-ip>:9000/game`, see `just tf staging output`).
3. **Release by PR.** `just release <sha>` opens a PR that pins the commit and its digest in `release.auto.tfvars`. The plan fails unless that commit has a successful `staging` deployment. Merging applies production.

Rolling back is a release PR with the previous SHA. The VM pulls by digest, so re-pushing a tag cannot change what runs. Images are pulled anonymously, so the GHCR package must stay public.

### Replacing VMs Without a Release

Run the `Terraform CI/CD` workflow manually on `main`:

- **replace_gameserver**: `gh workflow run terraform.yml --ref main -f replace_gameserver=true`

## CI/CD

[.github/workflows/terraform.yml](../.github/workflows/terraform.yml) runs on changes to `terraform/**`, `deploy/**` and the workflow:

- **Pull requests:** `fmt`, `validate` and Trivy IaC scan across all environments (`production`, `staging`, `monitoring`); a plan per environment, posted as PR comments.
- **Merge to `main`:** `production` and `monitoring` are planned and, if changed, applied in their respective GitHub Environments.

Staging is applied by the `Deploy to Staging` job in [.github/workflows/ci.yml](../.github/workflows/ci.yml) after every push to `main`.

### GitHub Actions Secrets

Core CloudStack & state secrets:

- `CLOUDSTACK_API_KEY`, `CLOUDSTACK_SECRET_KEY`
- `AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY` (S3 state bucket)
- `TF_VAR_SSH_KEYPAIRS` (JSON list, e.g. `["key1","key2"]`)
- `TF_VAR_SSH_ALLOWED_CIDRS` (JSON list, e.g. `["10.98.120.63/32"]`)
- `CLOUDSTACK_API_URL` (optional, defaults to `https://cloud.dibse.at/client/api`)

Monitoring secrets (enable central Monitoring VM & Remote-Write agents):

- `TF_VAR_MONITORING_REMOTE_WRITE_TOKEN` (random URL-safe Bearer token, >= 32 chars, e.g. `openssl rand -base64 36 | tr '+/' '-_'`)
- `TF_VAR_GRAFANA_ADMIN_PASSWORD` (admin password for Grafana, >= 12 chars)
- `TF_VAR_GRAFANA_DISCORD_WEBHOOK_URL` (optional, Discord channel → Integrations → Webhooks)
- `TF_VAR_MONITORING_REMOTE_WRITE_URL` (output `remote_write_url` from `monitoring`, e.g. `https://<monitoring-public-ip>/api/v1/write`)
- `TF_VAR_MONITORING_DATA_DISK_OFFERING` (optional, defaults to `custom`)

Monitoring repository variable (not secret):

- `MONITORING_CA_CERTIFICATE` (`just tf monitoring output -raw ca_certificate`)

## Local Usage

No credentials, SSH keypair names, or team IP addresses are committed to Git.

```bash
cp .env.example .env && chmod 600 .env    # CloudStack API and S3 credentials

# 1. Deploy the central monitoring VM first (requires active NetBird VPN)
cp terraform/environments/monitoring/terraform.tfvars.example terraform/environments/monitoring/terraform.tfvars
just tf monitoring init
just tf monitoring apply
just tf monitoring output                 # prints remote_write_url, grafana_url and ca_certificate

# 2. Configure remote_write_url, token and ca_certificate in production/staging tfvars (or GitHub Secrets/Variables)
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
