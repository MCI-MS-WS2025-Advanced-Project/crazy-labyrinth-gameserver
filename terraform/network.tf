resource "cloudstack_network" "main" {
  name             = var.network_name
  display_text     = var.network_name
  cidr             = var.network_cidr
  network_offering = var.network_offering
  zone             = var.zone_name
  project          = var.project_name

  lifecycle {
    prevent_destroy = true
  }
}

resource "cloudstack_ipaddress" "public" {
  network_id = cloudstack_network.main.id
  project    = var.project_name

  lifecycle {
    prevent_destroy = true
  }
}

resource "cloudstack_firewall" "ingress" {
  ip_address_id = cloudstack_ipaddress.public.id
  project       = var.project_name
  managed       = true

  rule {
    cidr_list = var.ssh_allowed_cidrs
    protocol  = "tcp"
    ports     = ["22"]
  }

  rule {
    cidr_list = ["0.0.0.0/0"]
    protocol  = "tcp"
    ports     = ["80", "443", "9000"]
  }
}

resource "cloudstack_egress_firewall" "egress" {
  network_id = cloudstack_network.main.id
  project    = var.project_name
  # Provider v0.6.0 panics on unknown egress rules when managed.
  managed = false

  rule {
    cidr_list = [var.network_cidr]
    protocol  = "tcp"
    ports     = ["53", "80", "443"]
  }

  rule {
    cidr_list = [var.network_cidr]
    protocol  = "udp"
    ports     = ["53"]
  }
}
