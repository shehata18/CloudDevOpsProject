# CloudDevOpsProject

## DevOps Graduation Project - iVolve Technologies

This project demonstrates a complete CI/CD pipeline using modern DevOps tools and practices.

## Architecture

- **Application**: Flask Web Application
- **Containerization**: Docker
- **Orchestration**: Kubernetes (Kubeadm on AWS EC2)
- **Infrastructure**: Terraform (AWS VPC, EC2, S3, CloudWatch)
- **CI/CD**: GitHub Actions + ArgoCD
- **Container Registry**: DockerHub
- **Security Scanning**: Trivy

## Infrastructure

### Existing Resources
- Kubernetes Cluster (Kubeadm)
  - 1x Master Node (EC2)
  - 2x Worker Nodes (EC2)

### To Be Provisioned (Optional)
- VPC with Public Subnets
- Internet Gateway
- Security Groups
- CloudWatch Monitoring

**Note**: Jenkins is replaced by GitHub Actions (no additional EC2 needed)

## Project Structure

```
CloudDevOpsProject/
├── app/                    # Flask application source code
├── docker/                 # Dockerfile and Docker configurations
├── kubernetes/             # Kubernetes manifests (namespace, deployment, service)
├── .github/                # GitHub Actions workflows
│   └── workflows/
│       ├── ci-cd.yml      # Main CI/CD pipeline
│       ├── docker-build-test.yml
│       └── terraform-validate.yml
├── terraform/              # Infrastructure as Code
│   ├── modules/
│   │   ├── network/       # VPC, Subnets, IGW, NACL
│   │   ├── server/        # EC2, Security Groups, CloudWatch
│   │   └── eks/           # (Bonus) EKS cluster module
│   ├── main.tf
│   ├── variables.tf
│   ├── outputs.tf
│   └── backend.tf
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
- Terraform installed (optional for additional infrastructure)

## Author

iVolve Technologies - DevOps Training Program

## License

MIT
