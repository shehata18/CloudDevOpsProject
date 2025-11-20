# Network Module - VPC, Subnets, IGW, NACL
module "network" {
  source = "./modules/network"

  project_name         = var.project_name
  environment          = var.environment
  vpc_cidr             = var.vpc_cidr
  public_subnet_cidrs  = var.public_subnet_cidrs
  availability_zones   = var.availability_zones
}

# Jenkins Server Module - EC2, Security Groups, CloudWatch
module "jenkins_server" {
  source = "./modules/server"

  project_name      = var.project_name
  environment       = var.environment
  vpc_id            = module.network.vpc_id
  subnet_id         = module.network.public_subnet_ids[0]
  instance_type     = var.jenkins_instance_type
  ami_id            = var.jenkins_ami
  key_name          = var.key_name
  allowed_ssh_cidr  = var.allowed_ssh_cidr
}
