module "environment" {
  source = "../../modules/environment"

  network_name           = "team06-staging-net"
  network_cidr           = "10.2.6.0/24"
  instance_name          = "gameserver-staging-0"
  management_server_name = "Group 06 | Staging"

  image_tag    = var.image_tag
  image_digest = var.image_digest
  compose_yaml = file("${path.root}/../../../deploy/compose.yaml")
  caddyfile    = file("${path.root}/../../../deploy/Caddyfile")

  ssh_keypairs      = var.ssh_keypairs
  ssh_allowed_cidrs = var.ssh_allowed_cidrs
}

