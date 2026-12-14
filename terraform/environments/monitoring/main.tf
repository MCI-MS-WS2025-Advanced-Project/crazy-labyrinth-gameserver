data "terraform_remote_state" "production" {
  count   = var.auto_discover_gameserver_ips ? 1 : 0
  backend = "s3"

  config = {
    bucket                      = "team06-terraform-state"
    key                         = "production/terraform.tfstate"
    region                      = "us-east-1"
    endpoints                   = { s3 = "https://s3.cloud.dibse.at" }
    use_path_style              = true
    skip_credentials_validation = true
    skip_metadata_api_check     = true
    skip_region_validation      = true
    skip_requesting_account_id  = true
  }
}

data "terraform_remote_state" "staging" {
  count   = var.auto_discover_gameserver_ips ? 1 : 0
  backend = "s3"

  config = {
    bucket                      = "team06-terraform-state"
    key                         = "staging/terraform.tfstate"
    region                      = "us-east-1"
    endpoints                   = { s3 = "https://s3.cloud.dibse.at" }
    use_path_style              = true
    skip_credentials_validation = true
    skip_metadata_api_check     = true
    skip_region_validation      = true
    skip_requesting_account_id  = true
  }
}

locals {
  discovered_gameserver_cidrs = compact([
    try("${data.terraform_remote_state.production[0].outputs.public_ip_address}/32", ""),
    try("${data.terraform_remote_state.staging[0].outputs.public_ip_address}/32", ""),
  ])
}

module "monitoring" {
  source = "../../modules/monitoring"

  network_name        = "team06-monitoring-net"
  network_cidr        = "10.3.6.0/24"
  instance_name       = "monitoring-0"
  instance_ip_address = "10.3.6.10"

  data_disk_offering = var.data_disk_offering
  data_disk_size_gb  = var.data_disk_size_gb

  ssh_keypairs               = var.ssh_keypairs
  ssh_allowed_cidrs          = var.ssh_allowed_cidrs
  monitoring_allowed_cidrs   = var.monitoring_allowed_cidrs
  remote_write_allowed_cidrs = distinct(concat(local.discovered_gameserver_cidrs, var.remote_write_allowed_cidrs))

  remote_write_token     = var.remote_write_token
  grafana_admin_user     = var.grafana_admin_user
  grafana_admin_password = var.grafana_admin_password

  grafana_discord_webhook_url = var.grafana_discord_webhook_url

  compose_yaml                    = file("${path.root}/../../../deploy/monitoring/compose.yaml")
  caddyfile                       = file("${path.root}/../../../deploy/monitoring/Caddyfile")
  prometheus_yml                  = file("${path.root}/../../../deploy/monitoring/prometheus.yml")
  grafana_datasource_yml          = file("${path.root}/../../../deploy/monitoring/grafana/provisioning/datasources/prometheus.yml")
  grafana_dashboards_yml          = file("${path.root}/../../../deploy/monitoring/grafana/provisioning/dashboards/dashboards.yml")
  grafana_overview_dashboard_json = file("${path.root}/../../../deploy/monitoring/grafana/dashboards/gameserver-overview.json")
  grafana_alerting_yml            = file("${path.root}/../../../deploy/monitoring/grafana/provisioning/alerting/gameserver.yml")
  grafana_contact_points_yml      = file("${path.root}/../../../deploy/monitoring/grafana/provisioning/alerting/contact-points.yml")

  host_files = {
    "/etc/ssh/sshd_config.d/00-hardening.conf"    = file("${path.root}/../../../deploy/host/sshd-hardening.conf")
    "/etc/systemd/journald.conf.d/retention.conf" = file("${path.root}/../../../deploy/host/journald-retention.conf")
    "/etc/docker/daemon.json"                     = file("${path.root}/../../../deploy/host/docker-daemon.json")
  }
}
