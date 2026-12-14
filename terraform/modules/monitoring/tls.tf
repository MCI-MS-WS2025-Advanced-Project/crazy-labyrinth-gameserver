# Agents pin this certificate as their CA, so remote_write is verified without a public CA.
resource "tls_private_key" "monitoring" {
  algorithm   = "ECDSA"
  ecdsa_curve = "P256"
}

resource "tls_self_signed_cert" "monitoring" {
  private_key_pem       = tls_private_key.monitoring.private_key_pem
  ip_addresses          = [local.monitoring_host]
  validity_period_hours = 87600
  allowed_uses          = ["digital_signature", "key_encipherment", "server_auth"]

  subject {
    common_name = local.monitoring_host
  }
}
