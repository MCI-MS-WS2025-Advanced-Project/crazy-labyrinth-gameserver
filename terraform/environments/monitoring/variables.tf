variable "ssh_keypairs" {
  description = "SSH keypair names registered in CloudStack for the monitoring VM (set via terraform.tfvars)"
  type        = list(string)
}

variable "ssh_allowed_cidrs" {
  description = "Source CIDRs allowed to access SSH TCP/22 (set via terraform.tfvars)"
  type        = list(string)
}

variable "monitoring_allowed_cidrs" {
  description = "Source CIDRs allowed to access Grafana UI on TCP/8443 (defaults to ssh_allowed_cidrs when empty)"
  type        = list(string)
  default     = []
}

variable "remote_write_allowed_cidrs" {
  description = "Additional source CIDRs allowed to push metrics to TCP/443 (/api/v1/write)"
  type        = list(string)
  default     = []
}

variable "auto_discover_gameserver_ips" {
  description = "Automatically allow staging and production public source-NAT IPs from their Terraform S3 remote state"
  type        = bool
  default     = true
}

variable "data_disk_offering" {
  description = "CloudStack disk offering name for the persistent /var/lib/monitoring volume ('custom', 'd1.10', 'd1.20', or 'd1.50')"
  type        = string
  default     = "custom"
}

variable "data_disk_size_gb" {
  description = "Size in GB of the persistent /var/lib/monitoring volume (used with 'custom'; set null for fixed-size offerings like 'd1.20')"
  type        = number
  default     = 20
  nullable    = true
}

variable "remote_write_token" {
  description = "Bearer token authenticating Prometheus remote_write pushes from staging and production (minimum 32 URL-safe characters)"
  type        = string
  sensitive   = true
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
}

variable "grafana_discord_webhook_url" {
  description = "Discord webhook for alert notifications; alerts are not delivered while empty"
  type        = string
  default     = ""
  sensitive   = true
}
