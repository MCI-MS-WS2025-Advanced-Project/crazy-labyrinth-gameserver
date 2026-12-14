output "network_id" {
  description = "CloudStack ID of the isolated monitoring network"
  value       = cloudstack_network.this.id
}

output "public_ip_address" {
  description = "Public IP address of the central monitoring VM"
  value       = cloudstack_ipaddress.public.ip_address
}

output "monitoring_private_ip" {
  description = "Private IP address of the central monitoring VM"
  value       = cloudstack_instance.monitoring.ip_address
}

output "data_volume_id" {
  description = "CloudStack ID of the persistent /var/lib/monitoring data disk"
  value       = cloudstack_disk.monitoring_data.id
}

output "remote_write_url" {
  description = "HTTPS Prometheus remote_write endpoint URL for staging and production gameservers"
  value       = "https://${local.monitoring_host}/api/v1/write"
}

output "grafana_url" {
  description = "HTTPS Grafana UI URL (restricted to monitoring_allowed_cidrs)"
  value       = "https://${local.monitoring_host}:8443/"
}

output "ca_certificate" {
  description = "Self-signed certificate of the monitoring VM, pinned by the remote_write agents"
  value       = tls_self_signed_cert.monitoring.cert_pem
}
