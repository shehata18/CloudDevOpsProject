# CloudDevOps Project - Setup Guide

## Prerequisites

### Required Tools
- [x] Git
- [x] AWS CLI configured with credentials
- [x] kubectl
- [x] Docker (for local testing)
- [x] Terraform (v1.5+)
- [x] Ansible (v2.15+)
- [x] GitHub Account
- [x] DockerHub Account

### Existing Infrastructure
- [x] 3 AWS EC2 instances
  - 1x Kubeadm Master Node
  - 2x Kubeadm Worker Nodes
- [x] Kubernetes cluster configured and running

---

## Phase 1: GitHub Repository Setup

### Step 1: Create GitHub Repository

1. Go to GitHub and create a new repository:
   - Name: `CloudDevOpsProject`
   - Visibility: Public
   - ✅ Initialize with README

2. Clone the repository:
```bash
git clone https://github.com/YOUR_USERNAME/CloudDevOpsProject.git
cd CloudDevOpsProject
```

### Step 2: Copy Project Files

Copy all files from this local directory to your cloned repository:

```bash
# Copy all project files
cp -r c:\Users\shehata\Desktop\ivolve-project\CloudDevOpsProject/* .

# Add all files
git add .
git commit -m "Initial commit: Complete project structure"
git push origin main
```

**✅ Deliverable**: GitHub repository URL

---

## Phase 2: Containerization with Docker

### Step 1: Update Dockerfile

Edit `docker/Dockerfile` if needed (already created).

### Step 2: Build Docker Image Locally (Optional Test)

```bash
# Build the image
docker build -f docker/Dockerfile -t flask-app:v1.0 .

# Test locally
docker run -p 5000:5000 flask-app:v1.0

# Visit http://localhost:5000
```

### Step 3: Create DockerHub Repository

1. Login to DockerHub
2. Create repository: `YOUR_USERNAME/flask-app`

### Step 4: Push to GitHub

```bash
git add docker/
git commit -m "Add Dockerfile and Docker configurations"
git push origin main
```

**✅ Deliverable**: Dockerfile committed to repository

---

## Phase 3: Deploy to Kubeadm Cluster

### Step 1: Access Your Master Node

SSH into your Kubeadm master node:

```bash
ssh -i your-key.pem ubuntu@MASTER_NODE_IP
```

### Step 2: Verify Cluster Status

```bash
kubectl get nodes
# Should show 1 master + 2 workers in Ready state

kubectl cluster-info
```

### Step 3: Update Kubernetes Manifests

Before deploying, update `kubernetes/deployment.yaml`:

```yaml
# Change this line:
image: YOUR_DOCKERHUB_USERNAME/flask-app:latest
# To:
image: yourusername/flask-app:latest
```

### Step 4: Deploy to Cluster

From your master node or local machine (with kubectl configured):

```bash
# Apply namespace
kubectl apply -f kubernetes/namespace.yaml

# Verify namespace
kubectl get namespace ivolve

# Apply deployment
kubectl apply -f kubernetes/deployment.yaml

# Apply service
kubectl apply -f kubernetes/service.yaml

# Check deployment status
kubectl get pods -n ivolve
kubectl get svc -n ivolve
kubectl get deployment -n ivolve
```

### Step 5: Access Your Application

Since we're using NodePort service (port 30080):

```bash
# Get node IP
kubectl get nodes -o wide

# Access application
curl http://NODE_IP:30080
# Or visit in browser: http://NODE_IP:30080
```

### Step 6: Commit Manifests

```bash
git add kubernetes/
git commit -m "Add Kubernetes manifests for ivolve namespace"
git push origin main
```

**✅ Deliverable**: YAML files committed to repository

---

## Phase 4: Terraform Infrastructure Provisioning

### Overview
We'll provision:
- VPC with public subnets
- Internet Gateway
- Network ACL
- Jenkins EC2 instance
- Security Groups
- S3 backend for Terraform state
- CloudWatch monitoring

### Step 1: Configure AWS Credentials

```bash
aws configure
# Enter: Access Key ID, Secret Access Key, Region (e.g., us-east-1)
```

### Step 2: Create S3 Bucket for Terraform State

```bash
aws s3 mb s3://clouddevops-tfstate-YOUR_NAME --region us-east-1
aws s3api put-bucket-versioning --bucket clouddevops-tfstate-YOUR_NAME --versioning-configuration Status=Enabled
```

### Step 3: Update Terraform Backend Configuration

Edit `terraform/backend.tf` and update the bucket name.

### Step 4: Initialize and Apply Terraform

```bash
cd terraform

# Initialize
terraform init

# Plan
terraform plan

# Apply
terraform apply
# Type 'yes' when prompted
```

### Step 5: Note Outputs

Terraform will output:
- Jenkins EC2 public IP
- VPC ID
- Subnet IDs

Save these for Ansible configuration.

### Step 6: Commit Terraform Files

```bash
git add terraform/
git commit -m "Add Terraform infrastructure modules"
git push origin main
```

**✅ Deliverable**: Terraform scripts committed

---

## Phase 5: Ansible Configuration Management

### Step 1: Configure Dynamic Inventory

Update `ansible/inventory/aws_ec2.yml` with your AWS region and filters.

### Step 2: Test Dynamic Inventory

```bash
cd ansible

# Test inventory
ansible-inventory -i inventory/aws_ec2.yml --list

# Ping Jenkins server
ansible -i inventory/aws_ec2.yml tag_Role_jenkins -m ping
```

### Step 3: Run Ansible Playbook

```bash
# Run playbook to install Jenkins
ansible-playbook -i inventory/aws_ec2.yml playbook.yml

# This will:
# - Install Git, Docker, Java
# - Install and configure Jenkins
# - Start Jenkins service
```

### Step 4: Access Jenkins

```bash
# Get initial admin password
ssh -i your-key.pem ubuntu@JENKINS_IP
sudo cat /var/lib/jenkins/secrets/initialAdminPassword
```

Visit: `http://JENKINS_IP:8080`

### Step 5: Commit Ansible Files

```bash
git add ansible/
git commit -m "Add Ansible playbooks and roles for Jenkins setup"
git push origin main
```

**✅ Deliverable**: Ansible modules committed

---

## Phase 6: Jenkins CI Pipeline

### Step 1: Configure Jenkins

1. Install required plugins:
   - Docker Pipeline
   - Git
   - Pipeline
   - Shared Library

2. Add credentials:
   - DockerHub credentials (ID: `dockerhub-creds`)
   - GitHub credentials (ID: `github-creds`)

### Step 2: Configure Shared Library

In Jenkins:
1. Manage Jenkins → System
2. Global Pipeline Libraries
3. Add library:
   - Name: `shared-library`
   - Default version: `main`
   - Retrieval method: Modern SCM
   - Source Code Management: Git
   - Project Repository: Your GitHub repo URL

### Step 3: Create Jenkins Pipeline Job

1. New Item → Pipeline
2. Name: `flask-app-ci`
3. Pipeline definition: Pipeline script from SCM
4. SCM: Git
5. Repository URL: Your GitHub repo
6. Script Path: `jenkins/Jenkinsfile`

### Step 4: Run Pipeline

Click "Build Now" and monitor the stages:
- Build Image
- Scan Image (Trivy)
- Push to DockerHub
- Delete Local Image
- Update Manifests
- Push Manifests

### Step 5: Commit Jenkins Files

```bash
git add jenkins/
git commit -m "Add Jenkins pipeline and shared library"
git push origin main
```

**✅ Deliverable**: Jenkinsfile and shared library committed

---

## Phase 7: ArgoCD Continuous Deployment

### Step 1: Install ArgoCD on Kubeadm Cluster

SSH to master node:

```bash
# Create namespace
kubectl create namespace argocd

# Install ArgoCD
kubectl apply -n argocd -f https://raw.githubusercontent.com/argoproj/argo-cd/stable/manifests/install.yaml

# Wait for pods to be ready
kubectl get pods -n argocd -w
```

### Step 2: Access ArgoCD UI

```bash
# Change service to NodePort
kubectl patch svc argocd-server -n argocd -p '{"spec": {"type": "NodePort"}}'

# Get NodePort
kubectl get svc argocd-server -n argocd

# Get initial password
kubectl -n argocd get secret argocd-initial-admin-secret -o jsonpath="{.data.password}" | base64 -d
```

Access: `http://NODE_IP:NODEPORT`
- Username: `admin`
- Password: (from above command)

### Step 3: Update ArgoCD Application Manifest

Edit `argocd/application.yaml` and update:
- `repoURL`: Your GitHub repository URL

### Step 4: Deploy ArgoCD Application

```bash
kubectl apply -f argocd/application.yaml

# Check application status
kubectl get applications -n argocd
```

### Step 5: Verify Sync

In ArgoCD UI:
- Application should show as "Synced" and "Healthy"
- Any changes to GitHub will auto-sync

### Step 6: Commit ArgoCD Configuration

```bash
git add argocd/
git commit -m "Add ArgoCD application configuration"
git push origin main
```

**✅ Deliverable**: ArgoCD application committed

---

## Phase 8: Documentation

### Create Architecture Diagram

Document your architecture in `docs/ARCHITECTURE.md` including:
- Infrastructure diagram
- CI/CD flow
- Network topology

### Update README

Ensure main README.md has:
- Project overview
- Setup instructions
- Architecture overview
- Screenshots

---

## Testing the Complete Pipeline

### End-to-End Test

1. Make a change to `app/templates/index.html`
2. Commit and push to GitHub
3. Jenkins pipeline triggers automatically
4. New Docker image is built and pushed
5. Kubernetes manifests are updated
6. ArgoCD detects changes and syncs
7. New pods are deployed to Kubeadm cluster
8. Access application at `http://NODE_IP:30080`

---

## Troubleshooting

### Kubernetes Issues
```bash
# Check pod logs
kubectl logs -n ivolve POD_NAME

# Describe pod
kubectl describe pod -n ivolve POD_NAME

# Check events
kubectl get events -n ivolve
```

### Jenkins Issues
```bash
# Check Jenkins logs
sudo journalctl -u jenkins -f

# Restart Jenkins
sudo systemctl restart jenkins
```

### ArgoCD Issues
```bash
# Check ArgoCD logs
kubectl logs -n argocd deployment/argocd-server

# Refresh application
argocd app sync flask-app
```

---

## Next Steps

1. ✅ Complete Phase 1-3 first (GitHub, Docker, Kubernetes)
2. ✅ Then move to Terraform (Phase 4)
3. ✅ Configure Jenkins with Ansible (Phase 5-6)
4. ✅ Finally setup ArgoCD (Phase 7)
5. ✅ Document everything (Phase 8)

---

## Important Notes

- Replace `YOUR_USERNAME` with your actual DockerHub/GitHub username
- Replace `NODE_IP` with your actual EC2 node IP addresses
- Keep your AWS credentials secure
- Use `.gitignore` to avoid committing sensitive files
- Tag your Docker images with version numbers for better tracking

---

## Support

For issues, refer to:
- Kubernetes docs: https://kubernetes.io/docs/
- ArgoCD docs: https://argo-cd.readthedocs.io/
- Terraform docs: https://www.terraform.io/docs/
- Ansible docs: https://docs.ansible.com/
