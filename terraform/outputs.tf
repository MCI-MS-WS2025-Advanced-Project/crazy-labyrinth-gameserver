output "network_id" {
  description = "CloudStack ID of the isolated network"
  value       = cloudstack_network.main.id
}

output "network_cidr" {
  description = "CIDR block of the isolated network"
  value       = cloudstack_network.main.cidr
}

output "public_ip_id" {
  description = "CloudStack ID of the Source NAT public IP"
  value       = cloudstack_ipaddress.public.id
}

output "public_ip_address" {
  description = "Public IP address of the production environment"
  value       = cloudstack_ipaddress.public.ip_address
}

output "gameserver_id" {
  description = "CloudStack ID of the production gameserver VM"
  value       = cloudstack_instance.gameserver.id
}

output "gameserver_private_ip" {
  description = "Private IP address of the production gameserver VM"
  value       = cloudstack_instance.gameserver.ip_address
}
