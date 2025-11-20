# Quick Start Guide - AWS EC2 Environment

## Your Current Setup ✅
- 3 EC2 instances with Kubeadm cluster
  - 1 Master Node
  - 2 Worker Nodes

---

## Step-by-Step Execution Plan

### **STEP 1: GitHub Setup** (15 minutes)

1. **Create GitHub repository**:
   - Go to https://github.com/new
   - Repository name: `CloudDevOpsProject`
   - Public repository
   - ✅ Add README
   - Click "Create repository"

2. **Clone and push local files**:
   ```bash
   # Clone your new repo
   git clone https://github.com/YOUR_USERNAME/CloudDevOpsProject.git
   
   # Copy files from this directory
   cd CloudDevOpsProject
   cp -r c:\Users\shehata\Desktop\ivolve-project\CloudDevOpsProject/* .
   
   # Push to GitHub
   git add .
   git commit -m "Initial commit: Complete DevOps project structure"
   git push origin main
   ```

**✅ Deliverable**: Repository URL

---

### **STEP 2: Test Docker Locally** (30 minutes)

1. **Build Docker image**:
   ```bash
   cd c:\Users\shehata\Desktop\ivolve-project\CloudDevOpsProject
   docker build -f docker/Dockerfile -t flask-app:v1.0 .
   ```

2. **Test locally**:
   ```bash
   docker run -p 5000:5000 flask-app:v1.0
   ```
   Visit: http://localhost:5000

3. **Create DockerHub repository**:
   - Login to https://hub.docker.com
   - Create repository: `YOUR_USERNAME/flask-app`

4. **Push to DockerHub**:
   ```bash
   docker login
   docker tag flask-app:v1.0 YOUR_USERNAME/flask-app:v1.0
   docker push YOUR_USERNAME/flask-app:v1.0
   ```

**✅ Deliverable**: Dockerfile committed, image on DockerHub

---

### **STEP 3: Deploy to Your Kubeadm Cluster** (45 minutes)

#### 3.1 Connect to Master Node

```bash
# SSH to your master node
ssh -i your-key.pem ubuntu@MASTER_NODE_IP

# Verify cluster
kubectl get nodes
# Expected: 3 nodes in Ready state
```

#### 3.2 Update Kubernetes Manifests

Before deploying, edit `kubernetes/deployment.yaml`:

```yaml
# Line 21: Update with your DockerHub username
image: YOUR_DOCKERHUB_USERNAME/flask-app:v1.0
```

#### 3.3 Deploy Application

```bash
# From your master node or local machine with kubectl configured

# Create namespace
kubectl apply -f kubernetes/namespace.yaml

# Deploy application
kubectl apply -f kubernetes/deployment.yaml

# Create service
kubectl apply -f kubernetes/service.yaml
```

#### 3.4 Verify Deployment

```bash
# Check pods
kubectl get pods -n ivolve
# Wait until all 3 pods are Running

# Check service
kubectl get svc -n ivolve
# Note the NodePort (should be 30080)

# Check deployment
kubectl get deployment -n ivolve
```

#### 3.5 Access Application

```bash
# Get any worker node IP
kubectl get nodes -o wide

# Access application
curl http://WORKER_NODE_IP:30080

# Or open in browser:
http://WORKER_NODE_IP:30080
```

**✅ Deliverable**: App running on Kubeadm cluster

---

### **STEP 4: Terraform - Provision Jenkins EC2** (2 hours)

**Note**: We'll create Terraform modules to provision:
- New VPC (or use existing)
- Jenkins EC2 instance
- Security groups
- S3 backend for state
- CloudWatch monitoring

#### 4.1 Setup AWS CLI

```bash
aws configure
# Enter your AWS credentials
```

#### 4.2 Create S3 Bucket for Terraform State

```bash
# Create bucket (replace YOUR_NAME)
aws s3 mb s3://clouddevops-tfstate-YOUR_NAME --region us-east-1

# Enable versioning
aws s3api put-bucket-versioning \
  --bucket clouddevops-tfstate-YOUR_NAME \
  --versioning-configuration Status=Enabled
```

#### 4.3 Update Terraform Configuration

The Terraform files are in `terraform/` directory. You'll need to:

1. Update `terraform/backend.tf` with your S3 bucket name
2. Update `terraform/terraform.tfvars` with your settings
3. Review modules in `terraform/modules/`

#### 4.4 Deploy Infrastructure

```bash
cd terraform

# Initialize
terraform init

# Plan (review what will be created)
terraform plan

# Apply
terraform apply
# Type 'yes' when prompted
```

#### 4.5 Note Outputs

Save the outputs:
- Jenkins EC2 IP address
- VPC ID
- Security Group IDs

**✅ Deliverable**: Jenkins EC2 running, Terraform files committed

---

### **STEP 5: Ansible - Configure Jenkins** (1.5 hours)

#### 5.1 Update Ansible Inventory

Edit `ansible/inventory/aws_ec2.yml` with your AWS region.

#### 5.2 Test Connectivity

```bash
cd ansible

# Test dynamic inventory
ansible-inventory -i inventory/aws_ec2.yml --list

# Ping Jenkins server
ansible -i inventory/aws_ec2.yml tag_Role_jenkins -m ping
```

#### 5.3 Run Playbook

```bash
# Install Jenkins and dependencies
ansible-playbook -i inventory/aws_ec2.yml playbook.yml
```

This will:
- Install Git, Docker, Java
- Install Jenkins
- Configure Jenkins service

#### 5.4 Access Jenkins

```bash
# SSH to Jenkins EC2
ssh -i your-key.pem ubuntu@JENKINS_IP

# Get initial password
sudo cat /var/lib/jenkins/secrets/initialAdminPassword
```

Visit: `http://JENKINS_IP:8080`

**✅ Deliverable**: Jenkins running and configured

---

### **STEP 6: Jenkins Pipeline** (2 hours)

#### 6.1 Configure Jenkins

1. **Install plugins**:
   - Docker Pipeline
   - Git
   - Pipeline
   - Pipeline: Shared Groovy Libraries

2. **Add credentials**:
   - Manage Jenkins → Credentials
   - Add DockerHub credentials (ID: `dockerhub-creds`)
   - Add GitHub credentials (ID: `github-creds`)

#### 6.2 Configure Shared Library

1. Manage Jenkins → System
2. Scroll to "Global Pipeline Libraries"
3. Add:
   - Name: `shared-library`
   - Default version: `main`
   - Retrieval method: Modern SCM
   - Git: Your GitHub repo URL
   - Library Path: `jenkins/shared-library`

#### 6.3 Create Pipeline Job

1. New Item → Pipeline
2. Name: `flask-app-ci`
3. Pipeline:
   - Definition: Pipeline script from SCM
   - SCM: Git
   - Repository URL: Your GitHub repo
   - Script Path: `jenkins/Jenkinsfile`
4. Save

#### 6.4 Run Pipeline

Click "Build Now"

Pipeline stages:
1. ✅ Build Docker image
2. ✅ Scan with Trivy (bonus)
3. ✅ Push to DockerHub
4. ✅ Delete local image
5. ✅ Update K8s manifests
6. ✅ Push to GitHub

**✅ Deliverable**: Working Jenkins pipeline

---

### **STEP 7: ArgoCD - Continuous Deployment** (1 hour)

#### 7.1 Install ArgoCD on Kubeadm

SSH to your master node:

```bash
# Create namespace
kubectl create namespace argocd

# Install ArgoCD
kubectl apply -n argocd -f \
  https://raw.githubusercontent.com/argoproj/argo-cd/stable/manifests/install.yaml

# Wait for pods
kubectl get pods -n argocd -w
```

#### 7.2 Expose ArgoCD UI

```bash
# Change to NodePort
kubectl patch svc argocd-server -n argocd \
  -p '{"spec": {"type": "NodePort"}}'

# Get port
kubectl get svc argocd-server -n argocd
# Note the NodePort (e.g., 30XXX)

# Get password
kubectl -n argocd get secret argocd-initial-admin-secret \
  -o jsonpath="{.data.password}" | base64 -d
```

#### 7.3 Access ArgoCD

Visit: `http://MASTER_NODE_IP:NODEPORT`
- Username: `admin`
- Password: (from above)

#### 7.4 Create Application

Update `argocd/application.yaml` with your GitHub repo URL, then:

```bash
kubectl apply -f argocd/application.yaml
```

#### 7.5 Verify

In ArgoCD UI:
- Application should appear
- Status: Synced & Healthy
- Click on app to see resources

**✅ Deliverable**: ArgoCD managing your app

---

### **STEP 8: Documentation** (1 hour)

1. **Update README.md**:
   - Add your repository URL
   - Add screenshots
   - Update architecture

2. **Create ARCHITECTURE.md**:
   - Draw infrastructure diagram
   - Document CI/CD flow
   - List all components

3. **Take screenshots**:
   - Running application
   - Jenkins pipeline
   - ArgoCD dashboard
   - Kubernetes pods

4. **Final commit**:
   ```bash
   git add .
   git commit -m "Complete documentation with screenshots"
   git push origin main
   ```

**✅ Deliverable**: Complete documentation

---

## Complete CI/CD Flow Test

### End-to-End Test:

1. **Make a change**:
   ```bash
   # Edit app/templates/index.html
   # Change title or add text
   ```

2. **Commit and push**:
   ```bash
   git add .
   git commit -m "Update homepage title"
   git push origin main
   ```

3. **Watch the magic**:
   - Jenkins detects change → builds new image
   - Pushes to DockerHub with new tag
   - Updates Kubernetes manifests
   - ArgoCD detects manifest change
   - Deploys new version to cluster
   - Pods rolling update

4. **Verify**:
   ```bash
   # Check new pods
   kubectl get pods -n ivolve
   
   # Visit application
   http://WORKER_NODE_IP:30080
   ```

---

## Timeline Summary

| Phase | Time | Status |
|-------|------|--------|
| 1. GitHub Setup | 15 min | ⏳ Start here |
| 2. Docker | 30 min | ⏳ |
| 3. Kubernetes Deploy | 45 min | ⏳ |
| 4. Terraform | 2 hours | ⏳ |
| 5. Ansible | 1.5 hours | ⏳ |
| 6. Jenkins | 2 hours | ⏳ |
| 7. ArgoCD | 1 hour | ⏳ |
| 8. Documentation | 1 hour | ⏳ |
| **Total** | **~9-10 hours** | |

---

## Important Information You'll Need

### Before Starting:

1. **AWS Information**:
   - [ ] Master node IP: _______________
   - [ ] Worker node IPs: _______________, _______________
   - [ ] SSH key file path: _______________
   - [ ] AWS Access Key ID: _______________
   - [ ] AWS Secret Key: _______________
   - [ ] AWS Region: _______________

2. **Accounts**:
   - [ ] GitHub username: _______________
   - [ ] DockerHub username: _______________

3. **Access**:
   - [ ] Can SSH to master node: Yes/No
   - [ ] kubectl works from master: Yes/No
   - [ ] Cluster has internet access: Yes/No

---

## Troubleshooting

### Can't access pods on NodePort?

```bash
# Check security group allows port 30080
# On AWS EC2, add inbound rule:
# Type: Custom TCP
# Port: 30080
# Source: 0.0.0.0/0
```

### Pods not starting?

```bash
# Check logs
kubectl logs -n ivolve POD_NAME

# Check events
kubectl get events -n ivolve --sort-by='.lastTimestamp'

# Describe pod
kubectl describe pod -n ivolve POD_NAME
```

### ArgoCD not syncing?

```bash
# Manual sync
kubectl get app -n argocd
argocd app sync flask-app

# Check ArgoCD logs
kubectl logs -n argocd deployment/argocd-application-controller
```

---

## What to Do NOW

### Immediate Next Steps:

1. **Create GitHub repository** (5 minutes)
   - Go to github.com/new
   - Name: CloudDevOpsProject
   - Create it

2. **Push this code** (5 minutes)
   ```bash
   git clone https://github.com/YOUR_USERNAME/CloudDevOpsProject.git
   cd CloudDevOpsProject
   # Copy files from c:\Users\shehata\Desktop\ivolve-project\CloudDevOpsProject
   git add .
   git commit -m "Initial commit"
   git push
   ```

3. **Test Docker locally** (10 minutes)
   ```bash
   docker build -f docker/Dockerfile -t flask-app:test .
   docker run -p 5000:5000 flask-app:test
   ```

4. **Deploy to your Kubeadm cluster** (20 minutes)
   - SSH to master
   - Apply manifests
   - Test access

---

**Ready to start? Begin with STEP 1! 🚀**
