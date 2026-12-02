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
  default     = "s2.1c512m"
}

variable "template_name" {
  description = "CloudStack OS template name"
  type        = string
  default     = "Ubuntu 24.04 LTS"
}

variable "ssh_keypairs" {
  description = "SSH keypair names registered in CloudStack for the gameserver VM (set via terraform.tfvars)"
  type        = list(string)
}

variable "ssh_allowed_cidrs" {
  description = "Source CIDRs allowed to access SSH TCP/22 (set via terraform.tfvars)"
  type        = list(string)
}
