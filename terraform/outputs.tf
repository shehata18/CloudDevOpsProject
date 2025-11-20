output "vpc_id" {
  description = "VPC ID"
  value       = module.network.vpc_id
}

output "public_subnet_ids" {
  description = "Public subnet IDs"
  value       = module.network.public_subnet_ids
}

output "jenkins_public_ip" {
  description = "Jenkins EC2 public IP"
  value       = module.jenkins_server.public_ip
}

output "jenkins_instance_id" {
  description = "Jenkins EC2 instance ID"
  value       = module.jenkins_server.instance_id
}

output "jenkins_security_group_id" {
  description = "Jenkins security group ID"
  value       = module.jenkins_server.security_group_id
}

output "jenkins_url" {
  description = "Jenkins access URL"
  value       = "http://${module.jenkins_server.public_ip}:8080"
}
