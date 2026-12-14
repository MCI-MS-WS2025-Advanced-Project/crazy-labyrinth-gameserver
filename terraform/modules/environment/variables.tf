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

variable "environment_name" {
  description = "Logical environment label attached to exported Prometheus metrics (e.g. production, staging)"
  type        = string
}

variable "network_name" {
  description = "Isolated guest network name"
  type        = string
}

variable "network_cidr" {
  description = "CIDR block of the isolated guest network"
  type        = string
}

variable "network_offering" {
  description = "CloudStack network offering name"
  type        = string
  default     = "DefaultIsolatedNetworkOfferingWithSourceNatService"
}

variable "instance_name" {
  description = "Gameserver VM name"
  type        = string
}

variable "instance_group" {
  description = "CloudStack instance group"
  type        = string
  default     = "gameserver"
}

variable "instance_ip_address" {
  description = "Fixed private IP of the gameserver VM; null lets CloudStack pick one"
  type        = string
  default     = null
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

variable "image_repository" {
  description = "Container image repository of the gameserver"
  type        = string
  default     = "ghcr.io/mci-ms-ws2025-advanced-project/crazy-labyrinth-gameserver"
}

variable "image_tag" {
  description = "Gameserver image tag (full commit SHA)"
  type        = string

  validation {
    condition     = can(regex("^[0-9a-f]{40}$", var.image_tag))
    error_message = "image_tag must be a full 40-character commit SHA, not a moving tag like latest or staging."
  }
}

variable "image_digest" {
  description = "Digest of image_tag; the VM pulls by digest, so an overwritten tag cannot change what runs"
  type        = string

  validation {
    condition     = can(regex("^sha256:[0-9a-f]{64}$", var.image_digest))
    error_message = "image_digest must look like sha256:<64 hex chars>."
  }
}

variable "compose_yaml" {
  description = "Content of the docker compose file deployed to the VM"
  type        = string
}

variable "caddyfile" {
  description = "Content of the Caddyfile deployed to the VM"
  type        = string
}

variable "prometheus_agent_yml_tftpl" {
  description = "Template content of deploy/prometheus-agent.yml.tftpl"
  type        = string
}

variable "monitoring_remote_write_url" {
  description = "HTTPS Prometheus remote_write endpoint URL on the central monitoring VM (leave empty to disable the agent sidecar)"
  type        = string
  default     = ""
}

variable "monitoring_remote_write_token" {
  description = "Bearer token authenticating Prometheus remote_write pushes to the central monitoring VM"
  type        = string
  default     = ""
  sensitive   = true
}

variable "monitoring_ca_certificate" {
  description = "PEM certificate of the central monitoring VM, used to verify remote_write"
  type        = string
  default     = ""
}

variable "management_server_name" {
  description = "Display name of this server in the management server lobby"
  type        = string
}

variable "ssh_keypairs" {
  description = "SSH keypair names registered in CloudStack for the gameserver VM"
  type        = list(string)
}

variable "ssh_allowed_cidrs" {
  description = "Source CIDRs allowed to access SSH TCP/22"
  type        = list(string)
}

variable "host_files" {
  description = "Host configuration files written by cloud-init, keyed by destination path"
  type        = map(string)
}
