output "public_ip_address" {
  description = "Public IP address of production"
  value       = module.environment.public_ip_address
}

output "websocket_url" {
  description = "Game client endpoint of production"
  value       = module.environment.websocket_url
}

output "gameserver_private_ip" {
  description = "Private IP address of the production gameserver VM"
  value       = module.environment.gameserver_private_ip
}

output "image_tag" {
  description = "Image tag running in production"
  value       = module.environment.image_tag
}

output "image_digest" {
  description = "Image digest running in production"
  value       = module.environment.image_digest
}
