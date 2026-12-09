locals {
  monitoring_host      = cloudstack_ipaddress.public.ip_address
  ui_allowed_cidrs     = distinct(length(var.monitoring_allowed_cidrs) > 0 ? var.monitoring_allowed_cidrs : var.ssh_allowed_cidrs)
  ingest_allowed_cidrs = distinct(concat(local.ui_allowed_cidrs, var.remote_write_allowed_cidrs))
  forwarded_ports      = [22, 443, 8443]
}

resource "cloudstack_network" "this" {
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

# The first IP associated with an isolated network becomes its source NAT IP.
resource "cloudstack_ipaddress" "public" {
  network_id = cloudstack_network.this.id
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

  # Grafana UI (HTTPS) - restricted to allowed admin/NetBird CIDRs
  rule {
    cidr_list = local.ui_allowed_cidrs
    protocol  = "tcp"
    ports     = ["8443"]
  }

  # Prometheus remote_write Receiver (HTTPS + Bearer token) - restricted to gameserver NAT IPs & admin CIDRs
  rule {
    cidr_list = local.ingest_allowed_cidrs
    protocol  = "tcp"
    ports     = ["443"]
  }
}

resource "cloudstack_egress_firewall" "egress" {
  network_id = cloudstack_network.this.id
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
