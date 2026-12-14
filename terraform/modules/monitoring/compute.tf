locals {
  monitoring_user_data = base64gzip(templatefile("${path.module}/cloud-init.yaml.tftpl", {
    monitoring_host                = local.monitoring_host
    host_files                     = var.host_files
    grafana_admin_user             = var.grafana_admin_user
    prometheus_retention_time      = var.prometheus_retention_time
    prometheus_retention_size      = var.prometheus_retention_size
    compose_b64                    = base64encode(var.compose_yaml)
    caddyfile_b64                  = base64encode(var.caddyfile)
    prometheus_yml_b64             = base64encode(var.prometheus_yml)
    grafana_datasource_b64         = base64encode(var.grafana_datasource_yml)
    grafana_dashboards_b64         = base64encode(var.grafana_dashboards_yml)
    grafana_overview_dashboard_b64 = base64encode(var.grafana_overview_dashboard_json)
    grafana_alerting_b64           = base64encode(var.grafana_alerting_yml)
    tls_certificate_b64            = base64encode(tls_self_signed_cert.monitoring.cert_pem)
    tls_private_key_b64            = base64encode(tls_private_key.monitoring.private_key_pem)
    remote_write_token_trimmed     = trimspace(var.remote_write_token)
    grafana_admin_password_b64     = base64encode(trimspace(var.grafana_admin_password))
    grafana_contact_points_b64     = base64encode(var.grafana_contact_points_yml)
    grafana_discord_webhook_b64    = base64encode(trimspace(var.grafana_discord_webhook_url))
  }))
}

resource "cloudstack_instance" "monitoring" {
  name             = var.instance_name
  display_name     = var.instance_name
  service_offering = var.service_offering
  template         = var.template_name
  zone             = var.zone_name
  network_id       = cloudstack_network.this.id
  ip_address       = var.instance_ip_address
  group            = var.instance_group
  project          = var.project_name
  keypairs         = var.ssh_keypairs
  user_data        = local.monitoring_user_data
  start_vm         = true
  expunge          = true

  # Kept in place: all disk offerings use host-local storage, so a replacement VM
  # could land on a host that cannot attach cloudstack_disk.monitoring_data.
  # user_data changes restart the VM, and cloud-init rewrites its files on every boot.
  lifecycle {
    ignore_changes = [keypairs]
  }
}

resource "cloudstack_port_forward" "monitoring" {
  ip_address_id = cloudstack_ipaddress.public.id
  project       = var.project_name
  managed       = true

  lifecycle {
    replace_triggered_by = [cloudstack_instance.monitoring.id]
  }

  dynamic "forward" {
    for_each = toset([for port in local.forwarded_ports : tostring(port)])
    content {
      protocol           = "tcp"
      private_port       = tonumber(forward.value)
      public_port        = tonumber(forward.value)
      virtual_machine_id = cloudstack_instance.monitoring.id
    }
  }
}
