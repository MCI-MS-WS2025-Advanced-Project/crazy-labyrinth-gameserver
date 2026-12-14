terraform {
  required_version = ">= 1.10.0"

  required_providers {
    cloudstack = {
      source = "cloudstack/cloudstack"
      # Pinned to 0.6.0 due to upstream regression in 0.7.0 for project-scoped
      # cloudstack_port_forward VMs (apache/cloudstack-terraform-provider#355).
      version = "= 0.6.0"
    }
    tls = {
      source  = "hashicorp/tls"
      version = "~> 4.0"
    }
  }

  backend "s3" {
    bucket                      = "team06-terraform-state"
    key                         = "monitoring/terraform.tfstate"
    region                      = "us-east-1"
    endpoints                   = { s3 = "https://s3.cloud.dibse.at" }
    use_path_style              = true
    use_lockfile                = true
    skip_credentials_validation = true
    skip_metadata_api_check     = true
    skip_region_validation      = true
    skip_requesting_account_id  = true
  }
}
