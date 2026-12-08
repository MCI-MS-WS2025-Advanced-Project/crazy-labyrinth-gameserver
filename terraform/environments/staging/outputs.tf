output "public_ip_address" {
  description = "Public IP address of staging"
  value       = module.environment.public_ip_address
}

output "websocket_url" {
  description = "Game client endpoint of staging"
  value       = module.environment.websocket_url
}

output "gameserver_private_ip" {
  description = "Private IP address of the staging gameserver VM"
  value       = module.environment.gameserver_private_ip
}

output "image_tag" {
  description = "Image tag running in staging"
  value       = module.environment.image_tag
}

output "image_digest" {
  description = "Image digest running in staging"
  value       = module.environment.image_digest
}
