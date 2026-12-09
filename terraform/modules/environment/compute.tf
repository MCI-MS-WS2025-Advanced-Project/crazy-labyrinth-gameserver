locals {
  gameserver_ports = [80, 9000]

  gameserver_image = "${var.image_repository}:${var.image_tag}@${var.image_digest}"

  monitoring_enabled = trimspace(var.monitoring_remote_write_url) != "" && trimspace(var.monitoring_remote_write_token) != ""

  prometheus_agent_yml = templatestring(var.prometheus_agent_yml_tftpl, {
    environment              = var.environment_name
    instance_name            = var.instance_name
    remote_write_url         = local.monitoring_enabled ? trimspace(var.monitoring_remote_write_url) : ""
    tls_insecure_skip_verify = var.monitoring_tls_insecure_skip_verify
  })

  gameserver_user_data = templatefile("${path.module}/cloud-init.yaml.tftpl", {
    image                  = local.gameserver_image
    compose_profiles       = local.monitoring_enabled ? "monitoring" : ""
    compose_b64            = base64encode(var.compose_yaml)
    caddyfile_b64          = base64encode(var.caddyfile)
    prometheus_agent_b64   = base64encode(local.prometheus_agent_yml)
    remote_write_token_b64 = base64encode(trimspace(var.monitoring_remote_write_token))
    gameserver_env = {
      GAME_ENVIRONMENT                    = var.environment_name
      GAME_SERVER_VERSION                 = substr(var.image_tag, 0, 7)
      MANAGEMENT_SERVER_PORT              = "9001"
      MANAGEMENT_METRICS_TAGS_APPLICATION = "amazing-labyrinth-gameserver"
      MANAGEMENT_METRICS_TAGS_ENVIRONMENT = var.environment_name
      MANAGEMENT_METRICS_TAGS_VERSION     = substr(var.image_tag, 0, 7)
      MANAGEMENT_SERVER_NAME              = var.management_server_name
      MANAGEMENT_SERVER_URI               = "ws://${cloudstack_ipaddress.public.ip_address}:9000/game"
    }
  })
}

# cloud-init only runs on first boot.
resource "terraform_data" "gameserver_release" {
  input = nonsensitive(sha256(local.gameserver_user_data))
}

resource "cloudstack_instance" "gameserver" {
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
  user_data        = local.gameserver_user_data
  start_vm         = true
  # Without expunge CloudStack keeps the name and IP reserved after destroy.
  expunge = true

  lifecycle {
    ignore_changes       = [keypairs]
    replace_triggered_by = [terraform_data.gameserver_release]
  }
}

resource "cloudstack_port_forward" "ssh" {
  ip_address_id = cloudstack_ipaddress.public.id
  project       = var.project_name
  managed       = true

  # CloudStack deletes a VM's rules on expunge, so they must be removed before the VM is.
  lifecycle {
    replace_triggered_by = [cloudstack_instance.gameserver.id]
  }

  forward {
    protocol           = "tcp"
    private_port       = 22
    public_port        = 22
    virtual_machine_id = cloudstack_instance.gameserver.id
  }
}
