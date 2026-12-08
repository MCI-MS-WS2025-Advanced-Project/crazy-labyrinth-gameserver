resource "cloudstack_loadbalancer_rule" "gameserver" {
  for_each = toset([for port in local.gameserver_ports : tostring(port)])

  name          = "${var.instance_group}-${each.key}"
  ip_address_id = cloudstack_ipaddress.public.id
  network_id    = cloudstack_network.this.id
  # Source-IP affinity keeps a player's WebSocket on the same instance.
  algorithm    = "source"
  protocol     = "tcp"
  public_port  = each.key
  private_port = each.key
  member_ids   = [cloudstack_instance.gameserver.id]
  project      = var.project_name

  # A public port can carry either a port forwarding rule or a load balancer rule, not both.
  depends_on = [cloudstack_port_forward.ssh]

  lifecycle {
    replace_triggered_by = [cloudstack_instance.gameserver.id]
  }
}
