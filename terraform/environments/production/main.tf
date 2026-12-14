module "environment" {
  source = "../../modules/environment"

  environment_name       = "production"
  network_name           = "team06-net"
  network_cidr           = "10.1.6.0/24"
  instance_name          = "gameserver-0"
  instance_ip_address    = "10.1.6.48"
  management_server_name = "Group 06 | Cloud"

  image_tag                  = var.image_tag
  image_digest               = var.image_digest
  compose_yaml               = file("${path.root}/../../../deploy/compose.yaml")
  caddyfile                  = file("${path.root}/../../../deploy/Caddyfile")
  prometheus_agent_yml_tftpl = file("${path.root}/../../../deploy/prometheus-agent.yml.tftpl")

  host_files = {
    "/etc/ssh/sshd_config.d/00-hardening.conf"    = file("${path.root}/../../../deploy/host/sshd-hardening.conf")
    "/etc/systemd/journald.conf.d/retention.conf" = file("${path.root}/../../../deploy/host/journald-retention.conf")
    "/etc/docker/daemon.json"                     = file("${path.root}/../../../deploy/host/docker-daemon.json")
  }

  monitoring_remote_write_url   = var.monitoring_remote_write_url
  monitoring_remote_write_token = var.monitoring_remote_write_token
  monitoring_ca_certificate     = var.monitoring_ca_certificate

  ssh_keypairs      = var.ssh_keypairs
  ssh_allowed_cidrs = var.ssh_allowed_cidrs
}

moved {
  from = cloudstack_network.main
  to   = module.environment.cloudstack_network.this
}

moved {
  from = cloudstack_ipaddress.public
  to   = module.environment.cloudstack_ipaddress.public
}

moved {
  from = cloudstack_firewall.ingress
  to   = module.environment.cloudstack_firewall.ingress
}

moved {
  from = cloudstack_egress_firewall.egress
  to   = module.environment.cloudstack_egress_firewall.egress
}

moved {
  from = terraform_data.gameserver_release
  to   = module.environment.terraform_data.gameserver_release
}

moved {
  from = cloudstack_instance.gameserver
  to   = module.environment.cloudstack_instance.gameserver
}

moved {
  from = cloudstack_port_forward.gameserver_public
  to   = module.environment.cloudstack_port_forward.ssh
}
