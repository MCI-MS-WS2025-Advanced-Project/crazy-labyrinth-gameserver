output "network_id" {
  description = "CloudStack ID of the isolated network"
  value       = cloudstack_network.this.id
}

output "public_ip_address" {
  description = "Public (source NAT) IP address of the environment"
  value       = cloudstack_ipaddress.public.ip_address
}

output "gameserver_id" {
  description = "CloudStack ID of the gameserver VM"
  value       = cloudstack_instance.gameserver.id
}

output "gameserver_private_ip" {
  description = "Private IP address of the gameserver VM"
  value       = cloudstack_instance.gameserver.ip_address
}

output "websocket_url" {
  description = "Game client endpoint"
  value       = "ws://${cloudstack_ipaddress.public.ip_address}:9000/game"
}

output "image_tag" {
  description = "Deployed gameserver image tag"
  value       = var.image_tag
}

output "image_digest" {
  description = "Deployed gameserver image digest"
  value       = var.image_digest
}
