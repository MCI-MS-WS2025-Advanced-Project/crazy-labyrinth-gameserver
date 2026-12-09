# Persistent CloudStack data volume mounted at /var/lib/monitoring for
# Prometheus TSDB, Grafana state, and Caddy internal PKI certificates.
resource "cloudstack_disk" "monitoring_data" {
  name               = "${var.instance_name}-data"
  attach             = true
  reattach_on_change = true
  disk_offering      = var.data_disk_offering
  size               = var.data_disk_size_gb
  virtual_machine_id = cloudstack_instance.monitoring.id
  project            = var.project_name
  zone               = var.zone_name

  lifecycle {
    prevent_destroy = true
  }
}
