variable "image_tag" {
  description = "Gameserver image tag (full commit SHA) deployed to staging (set by CI to the commit being deployed)"
  type        = string
}

variable "image_digest" {
  description = "Digest of image_tag"
  type        = string
}

variable "ssh_keypairs" {
  description = "SSH keypair names registered in CloudStack for the gameserver VM (set via terraform.tfvars)"
  type        = list(string)
}

variable "ssh_allowed_cidrs" {
  description = "Source CIDRs allowed to access SSH TCP/22 (set via terraform.tfvars)"
  type        = list(string)
}

variable "monitoring_remote_write_url" {
  description = "HTTPS Prometheus remote_write endpoint URL of the central monitoring VM (optional)"
  type        = string
  default     = ""
}

variable "monitoring_remote_write_token" {
  description = "Bearer token authenticating Prometheus remote_write pushes to the central monitoring VM (optional)"
  type        = string
  default     = ""
  sensitive   = true
}

variable "monitoring_tls_insecure_skip_verify" {
  description = "Skip TLS certificate verification when the central monitoring VM uses Caddy internal self-signed certificates"
  type        = bool
  default     = true
}
