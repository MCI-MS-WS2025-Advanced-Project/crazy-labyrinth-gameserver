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
  start_vm         = true

  lifecycle {
    prevent_destroy = true
    ignore_changes  = [keypairs]
  }
}

resource "cloudstack_port_forward" "gameserver" {
  ip_address_id = cloudstack_ipaddress.public.id
  project       = var.project_name
  managed       = true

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
