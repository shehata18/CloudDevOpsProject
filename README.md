# CloudDevOpsProject

## DevOps Graduation Project - iVolve Technologies

This project demonstrates a complete CI/CD pipeline using modern DevOps tools and practices.

## Architecture

- **Application**: Flask Web Application
- **Containerization**: Docker
- **Orchestration**: Kubernetes (Kubeadm on AWS EC2)
- **Infrastructure**: Terraform (AWS VPC, EC2, S3, CloudWatch)
- **Configuration**: Ansible (Jenkins setup)
- **CI**: Jenkins with Shared Library
- **CD**: ArgoCD
- **Container Registry**: DockerHub

## Infrastructure

### Existing Resources
- Kubernetes Cluster (Kubeadm)
  - 1x Master Node (EC2)
  - 2x Worker Nodes (EC2)

### To Be Provisioned
- Jenkins Server (EC2)
- VPC with Public Subnets
- Internet Gateway
- Security Groups
- CloudWatch Monitoring

## Project Structure

```
CloudDevOpsProject/
├── app/                    # Flask application source code
├── docker/                 # Dockerfile and Docker configurations
├── kubernetes/             # Kubernetes manifests (namespace, deployment, service)
├── terraform/              # Infrastructure as Code
│   ├── modules/
│   │   ├── network/       # VPC, Subnets, IGW, NACL
│   │   ├── server/        # EC2, Security Groups, CloudWatch
│   │   └── eks/           # (Bonus) EKS cluster module
│   ├── main.tf
│   ├── variables.tf
│   ├── outputs.tf
│   └── backend.tf
├── ansible/                # Configuration management
│   ├── roles/
│   │   ├── common/        # Git, Docker, Java installation
│   │   └── jenkins/       # Jenkins installation and configuration
│   ├── inventory/
│   │   └── aws_ec2.yml    # Dynamic inventory
│   └── playbook.yml
├── jenkins/                # CI Pipeline
│   ├── Jenkinsfile
│   └── shared-library/
│       └── vars/
├── argocd/                 # CD Configuration
│   └── application.yaml
└── docs/                   # Documentation
    ├── SETUP.md
    └── ARCHITECTURE.md
```

## Quick Start

See [docs/SETUP.md](docs/SETUP.md) for detailed setup instructions.

## Prerequisites

- AWS Account with configured credentials
- GitHub Account
- DockerHub Account
- kubectl installed
- Terraform installed
- Ansible installed

## Author

iVolve Technologies - DevOps Training Program

## License

MIT
