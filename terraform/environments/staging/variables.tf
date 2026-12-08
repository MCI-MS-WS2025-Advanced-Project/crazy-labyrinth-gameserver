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
