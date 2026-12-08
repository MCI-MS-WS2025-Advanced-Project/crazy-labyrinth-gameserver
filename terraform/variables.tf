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
  description = "Isolated guest network name"
  type        = string
  default     = "team06-net"
}

variable "network_cidr" {
  description = "CIDR block of the isolated guest network"
  type        = string
  default     = "10.1.6.0/24"
}

variable "network_offering" {
  description = "CloudStack network offering name"
  type        = string
  default     = "DefaultIsolatedNetworkOfferingWithSourceNatService"
}

variable "instance_name" {
  description = "Production gameserver VM name"
  type        = string
  default     = "gameserver-0"
}

variable "instance_group" {
  description = "CloudStack instance group"
  type        = string
  default     = "gameserver"
}

variable "instance_ip_address" {
  description = "Private IP address assigned to the gameserver VM"
  type        = string
  default     = "10.1.6.48"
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
  description = "Gameserver image tag (full commit SHA) deployed to production; bumped via PR in release.auto.tfvars"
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

variable "management_server_name" {
  description = "Display name of this server in the management server lobby"
  type        = string
  default     = "Group 06 | Cloud"
}

variable "ssh_keypairs" {
  description = "SSH keypair names registered in CloudStack for the gameserver VM (set via terraform.tfvars)"
  type        = list(string)
}

variable "ssh_allowed_cidrs" {
  description = "Source CIDRs allowed to access SSH TCP/22 (set via terraform.tfvars)"
  type        = list(string)
}
