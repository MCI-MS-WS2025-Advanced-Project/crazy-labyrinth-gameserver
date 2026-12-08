locals {
  gameserver_image = "${var.image_repository}:${var.image_tag}@${var.image_digest}"

  gameserver_user_data = templatefile("${path.module}/cloud-init.yaml.tftpl", {
    image         = local.gameserver_image
    compose_b64   = base64encode(file("${path.module}/../deploy/compose.yaml"))
    caddyfile_b64 = base64encode(file("${path.module}/../deploy/Caddyfile"))
    gameserver_env = {
      GAME_SERVER_VERSION    = substr(var.image_tag, 0, 7)
      MANAGEMENT_SERVER_NAME = var.management_server_name
      MANAGEMENT_SERVER_URI  = "ws://${cloudstack_ipaddress.public.ip_address}:9000/game"
    }
  })
}

# cloud-init only runs on first boot, so any change to the rendered user data must produce a fresh VM.
resource "terraform_data" "gameserver_release" {
  input = sha256(local.gameserver_user_data)
}

resource "cloudstack_instance" "gameserver" {
  name             = var.instance_name
  display_name     = var.instance_name
  service_offering = var.service_offering
  template         = var.template_name
  zone             = var.zone_name
  network_id       = cloudstack_network.main.id
  ip_address       = var.instance_ip_address
  group            = var.instance_group
  project          = var.project_name
  keypairs         = var.ssh_keypairs
  user_data        = local.gameserver_user_data
  start_vm         = true
  # Without expunge the destroyed VM keeps its name and IP reserved, which blocks the replacement.
  expunge = true

  lifecycle {
    ignore_changes       = [keypairs]
    replace_triggered_by = [terraform_data.gameserver_release]
  }
}

# The old address still held rule IDs that CloudStack deleted together with the replaced VM;
# deleting them fails with API error 530, so Terraform forgets them instead.
removed {
  from = cloudstack_port_forward.gameserver

  lifecycle {
    destroy = false
  }
}

resource "cloudstack_port_forward" "gameserver_public" {
  ip_address_id = cloudstack_ipaddress.public.id
  project       = var.project_name
  managed       = true

  # CloudStack drops a VM's port forwarding rules when it expunges the VM. Replacing this resource
  # together with the VM deletes the rules while they still exist and recreates them afterwards.
  lifecycle {
    replace_triggered_by = [cloudstack_instance.gameserver.id]
  }

  forward {
    protocol           = "tcp"
    private_port       = 22
    public_port        = 22
    virtual_machine_id = cloudstack_instance.gameserver.id
  }

  forward {
    protocol           = "tcp"
    private_port       = 80
    public_port        = 80
    virtual_machine_id = cloudstack_instance.gameserver.id
  }

  forward {
    protocol           = "tcp"
    private_port       = 443
    public_port        = 443
    virtual_machine_id = cloudstack_instance.gameserver.id
  }

  forward {
    protocol           = "tcp"
    private_port       = 9000
    public_port        = 9000
    virtual_machine_id = cloudstack_instance.gameserver.id
  }
}
