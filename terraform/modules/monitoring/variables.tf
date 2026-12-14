variable "project_name" {
  description = "CloudStack project name"
  type        = string
  default     = "team06"
}

variable "zone_name" {
  description = "CloudStack availability zone"
  type        = string
  default     = "zone1"
}

variable "network_name" {
  description = "Isolated guest network name for the monitoring stack"
  type        = string
  default     = "team06-monitoring-net"
}

variable "network_cidr" {
  description = "CIDR block of the isolated monitoring guest network"
  type        = string
  default     = "10.3.6.0/24"
}

variable "network_offering" {
  description = "CloudStack network offering name"
  type        = string
  default     = "DefaultIsolatedNetworkOfferingWithSourceNatService"
}

variable "instance_name" {
  description = "Monitoring VM name"
  type        = string
  default     = "monitoring-0"
}

variable "instance_group" {
  description = "CloudStack instance group"
  type        = string
  default     = "monitoring"
}

variable "instance_ip_address" {
  description = "Fixed private IP of the monitoring VM; null lets CloudStack pick one"
  type        = string
  default     = "10.3.6.10"
}

variable "service_offering" {
  description = "CloudStack compute service offering"
  type        = string
  default     = "s2.2c2g"
}

variable "template_name" {
  description = "CloudStack OS template name"
  type        = string
  default     = "Ubuntu 24.04 LTS"
}

variable "data_disk_offering" {
  description = "CloudStack disk offering name for the persistent /var/lib/monitoring volume ('custom', 'd1.10', 'd1.20', 'd1.50')"
  type        = string
  default     = "custom"
}

variable "data_disk_size_gb" {
  description = "Size in GB of the persistent /var/lib/monitoring volume (used with 'custom'; set null for fixed-size offerings like 'd1.20')"
  type        = number
  default     = 20
  nullable    = true
}

variable "ssh_keypairs" {
  description = "SSH keypair names registered in CloudStack for the monitoring VM"
  type        = list(string)
}

variable "ssh_allowed_cidrs" {
  description = "Source CIDRs allowed to access SSH TCP/22"
  type        = list(string)
}

variable "monitoring_allowed_cidrs" {
  description = "Source CIDRs allowed to access Grafana UI on TCP/8443 (defaults to ssh_allowed_cidrs when empty)"
  type        = list(string)
  default     = []
}

variable "remote_write_allowed_cidrs" {
  description = "Source CIDRs (e.g. staging & production gameserver public NAT IPs) allowed to push metrics to TCP/443 (/api/v1/write)"
  type        = list(string)
  default     = []
}

variable "remote_write_token" {
  description = "Bearer token authenticating Prometheus remote_write requests on TCP/443 (minimum 32 URL-safe characters)"
  type        = string
  sensitive   = true

  validation {
    condition     = length(trimspace(var.remote_write_token)) >= 32 && can(regex("^[A-Za-z0-9._~+/=-]+$", trimspace(var.remote_write_token)))
    error_message = "remote_write_token must be at least 32 characters long and contain only URL/header-safe characters (A-Z, a-z, 0-9, ., _, ~, +, /, =, -)."
  }
}

variable "grafana_admin_user" {
  description = "Admin username for Grafana"
  type        = string
  default     = "admin"
}

variable "grafana_admin_password" {
  description = "Admin password for Grafana (minimum 12 characters)"
  type        = string
  sensitive   = true

  validation {
    condition     = length(trimspace(var.grafana_admin_password)) >= 12
    error_message = "grafana_admin_password must be at least 12 characters long."
  }
}

variable "prometheus_retention_time" {
  description = "Prometheus TSDB retention duration"
  type        = string
  default     = "30d"
}

variable "prometheus_retention_size" {
  description = "Maximum Prometheus TSDB storage size on /var/lib/monitoring"
  type        = string
  default     = "15GB"
}

variable "compose_yaml" {
  description = "Content of deploy/monitoring/compose.yaml"
  type        = string
}

variable "caddyfile" {
  description = "Content of deploy/monitoring/Caddyfile"
  type        = string
}

variable "prometheus_yml" {
  description = "Content of deploy/monitoring/prometheus.yml"
  type        = string
}

variable "grafana_datasource_yml" {
  description = "Content of deploy/monitoring/grafana/provisioning/datasources/prometheus.yml"
  type        = string
}

variable "grafana_dashboards_yml" {
  description = "Content of deploy/monitoring/grafana/provisioning/dashboards/dashboards.yml"
  type        = string
}

variable "grafana_overview_dashboard_json" {
  description = "Content of deploy/monitoring/grafana/dashboards/gameserver-overview.json"
  type        = string
}

variable "grafana_alerting_yml" {
  description = "Content of deploy/monitoring/grafana/provisioning/alerting/gameserver.yml"
  type        = string
}

variable "grafana_contact_points_yml" {
  description = "Content of deploy/monitoring/grafana/provisioning/alerting/contact-points.yml"
  type        = string
}

variable "grafana_discord_webhook_url" {
  description = "Discord webhook for alert notifications; alerts are not delivered while empty"
  type        = string
  default     = ""
  sensitive   = true
}

variable "data_snapshot_max" {
  description = "Number of daily snapshots of the monitoring data volume to keep"
  type        = number
  default     = 7
}

variable "host_files" {
  description = "Host configuration files written by cloud-init, keyed by destination path"
  type        = map(string)
}
