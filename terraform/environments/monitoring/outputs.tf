output "public_ip_address" {
  description = "Public IP address of the central monitoring VM"
  value       = module.monitoring.public_ip_address
}

output "monitoring_private_ip" {
  description = "Private IP address of the central monitoring VM"
  value       = module.monitoring.monitoring_private_ip
}

output "data_volume_id" {
  description = "CloudStack ID of the persistent /var/lib/monitoring data disk"
  value       = module.monitoring.data_volume_id
}

output "remote_write_url" {
  description = "HTTPS Prometheus remote_write endpoint URL for staging and production gameservers"
  value       = module.monitoring.remote_write_url
}

output "grafana_url" {
  description = "HTTPS Grafana UI URL (restricted to monitoring_allowed_cidrs)"
  value       = module.monitoring.grafana_url
}

output "ca_certificate" {
  description = "Value for the MONITORING_CA_CERTIFICATE repository variable"
  value       = module.monitoring.ca_certificate
}
