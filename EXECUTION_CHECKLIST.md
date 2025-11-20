# CloudDevOps Project - Execution Checklist

## ✅ Pre-Execution Checklist

### Information Gathering
- [ ] AWS Master Node IP: _______________
- [ ] AWS Worker Node 1 IP: _______________
- [ ] AWS Worker Node 2 IP: _______________
- [ ] SSH Key Path: _______________
- [ ] GitHub Username: _______________
- [ ] DockerHub Username: _______________
- [ ] DockerHub Access Token: _______________ (create at hub.docker.com/settings/security)
- [ ] GitHub Personal Access Token: _______________ (create at github.com/settings/tokens)

### Verify Access
- [ ] Can SSH to Kubeadm master node
- [ ] kubectl works from master node
- [ ] All 3 nodes show as "Ready" (`kubectl get nodes`)
- [ ] Git installed and configured
- [ ] Docker installed locally (for testing - optional)
- [ ] GitHub account created
- [ ] DockerHub account created

---

## 📋 Phase 1: GitHub Repository & Secrets (20 mins)

### Tasks
- [ ] Create GitHub repository named "CloudDevOpsProject"
- [ ] Make it public
- [ ] Initialize with README

- [ ] **Create DockerHub Access Token**:
  - [ ] Go to https://hub.docker.com/settings/security
  - [ ] Create new token named "github-actions"
  - [ ] Copy token (save it!)

- [ ] **Create GitHub Personal Access Token**:
  - [ ] Go to https://github.com/settings/tokens
  - [ ] Generate new token (classic)
  - [ ] Select scope: `repo` (all)
  - [ ] Copy token (save it!)

- [ ] **Add GitHub Secrets**:
  - [ ] Go to repository → Settings → Secrets and variables → Actions
  - [ ] Add secret: `DOCKERHUB_USERNAME` = your DockerHub username
  - [ ] Add secret: `DOCKERHUB_TOKEN` = DockerHub token
  - [ ] Add secret: `GH_PAT` = GitHub personal access token

- [ ] **Push code to GitHub**:
  ```bash
  cd CloudDevOpsProject
  git init
  git add .
  git commit -m "Initial commit with GitHub Actions"
  git branch -M main
  git remote add origin https://github.com/YOUR_USERNAME/CloudDevOpsProject.git
  git push -u origin main
  ```

- [ ] Update placeholders in files:
  - [ ] `kubernetes/deployment.yaml` - Line 21: DockerHub username
  - [ ] `argocd/application.yaml` - Line 11: GitHub repo URL

### Verification
- [ ] GitHub Actions workflow starts automatically
- [ ] Go to Actions tab and see "CI/CD Pipeline" running
- [ ] All 3 secrets visible in Settings → Secrets

### Deliverable
- [ ] GitHub repository URL: _______________
- [ ] First workflow run completed successfully

---

## 📋 Phase 2: Docker Testing (30 mins)

### Tasks
- [ ] Build Docker image locally:
  ```bash
  cd CloudDevOpsProject
  docker build -f docker/Dockerfile -t flask-app:test .
  ```
- [ ] Test image locally:
  ```bash
  docker run -p 5000:5000 flask-app:test
  ```
- [ ] Verify at http://localhost:5000
- [ ] Create DockerHub repository: `YOUR_USERNAME/flask-app`
- [ ] Login to DockerHub:
  ```bash
  docker login
  ```
- [ ] Tag and push test image:
  ```bash
  docker tag flask-app:test YOUR_USERNAME/flask-app:v1.0
  docker push YOUR_USERNAME/flask-app:v1.0
  ```

### Verification
- [ ] Image visible on DockerHub
- [ ] Application loads in browser

### Deliverable
- [ ] Dockerfile committed to GitHub
- [ ] Image on DockerHub: _______________

---

## 📋 Phase 3: Kubernetes Deployment (45 mins)

### Tasks
- [ ] SSH to Kubeadm master node
- [ ] Verify cluster status:
  ```bash
  kubectl get nodes
  kubectl cluster-info
  ```
- [ ] Clone your GitHub repository on master:
  ```bash
  git clone https://github.com/YOUR_USERNAME/CloudDevOpsProject.git
  cd CloudDevOpsProject
  ```
- [ ] Apply Kubernetes manifests:
  ```bash
  kubectl apply -f kubernetes/namespace.yaml
  kubectl apply -f kubernetes/deployment.yaml
  kubectl apply -f kubernetes/service.yaml
  ```
- [ ] Verify deployment:
  ```bash
  kubectl get pods -n ivolve
  kubectl get svc -n ivolve
  kubectl get deployment -n ivolve
  ```
- [ ] Get NodePort and test:
  ```bash
  kubectl get svc -n ivolve
  # Note the NodePort (30080)
  curl http://WORKER_NODE_IP:30080
  ```

### Verification
- [ ] 3 pods running in `ivolve` namespace
- [ ] Service accessible via NodePort
- [ ] Application loads in browser

### Deliverable
- [ ] Application URL: http://_______________:30080
- [ ] Screenshot of running pods

---

## Phase 4: Terraform Infrastructure (Optional - 2 hours)

**Note**: This phase is optional since we're using GitHub Actions instead of Jenkins.
You can skip this if you don't need additional AWS infrastructure.

### Tasks (Optional)

If you want to provision additional AWS infrastructure:

```bash
# Create S3 bucket for state
aws s3 mb s3://clouddevops-tfstate-YOUR_NAME --region us-east-1

# Update terraform/backend.tf with bucket name
# Create terraform/terraform.tfvars from example

cd terraform
terraform init
terraform plan
terraform apply
```

**✅ Deliverable**: Additional infrastructure provisioned (optional)

### Verification
- [ ] Jenkins EC2 instance running
- [ ] VPC created with 2 subnets
- [ ] Security groups configured
- [ ] CloudWatch alarms created

### Deliverable
- [ ] Jenkins EC2 IP: _______________
- [ ] VPC ID: _______________
- [ ] Terraform files committed to GitHub

---

## 📋 Phase 5: ArgoCD Setup (1 hour)

**Note**: Ansible and Jenkins phases are removed since we're using GitHub Actions.

### Tasks
- [ ] Update `ansible/ansible.cfg` with SSH key path
- [ ] Update `ansible/inventory/aws_ec2.yml` with region
- [ ] Test dynamic inventory:
  ```bash
  cd ansible
  ansible-inventory -i inventory/aws_ec2.yml --list
  ```
- [ ] Test connectivity:
  ```bash
  ansible -i inventory/aws_ec2.yml tag_Role_jenkins -m ping
  ```
- [ ] Run Ansible playbook:
  ```bash
  ansible-playbook -i inventory/aws_ec2.yml playbook.yml
  ```
- [ ] Wait for playbook completion (~10-15 mins)
- [ ] SSH to Jenkins EC2 and get initial password:
  ```bash
  ssh -i your-key.pem ubuntu@JENKINS_IP
  sudo cat /var/lib/jenkins/secrets/initialAdminPassword
  ```

### Verification
- [ ] Jenkins accessible at http://JENKINS_IP:8080
- [ ] Docker installed on Jenkins server
- [ ] Java installed on Jenkins server

### Deliverable
- [ ] Jenkins URL: http://_______________:8080
- [ ] Jenkins initial password: _______________
- [ ] Ansible files committed to GitHub

---

## 📋 Phase 6: Jenkins Pipeline (2 hours)


### Tasks
- [ ] SSH to Kubeadm master node
- [ ] Install ArgoCD:
  ```bash
  kubectl create namespace argocd
  kubectl apply -n argocd -f https://raw.githubusercontent.com/argoproj/argo-cd/stable/manifests/install.yaml
  ```
- [ ] Wait for pods:
  ```bash
  kubectl get pods -n argocd -w
  ```
- [ ] Expose ArgoCD server:
  ```bash
  kubectl patch svc argocd-server -n argocd -p '{"spec": {"type": "NodePort"}}'
  ```
- [ ] Get NodePort:
  ```bash
  kubectl get svc argocd-server -n argocd
  ```
- [ ] Get admin password:
  ```bash
  kubectl -n argocd get secret argocd-initial-admin-secret -o jsonpath="{.data.password}" | base64 -d
  ```
- [ ] Access ArgoCD UI
- [ ] Login with admin credentials
- [ ] Update `argocd/application.yaml` with your repo URL
- [ ] Apply ArgoCD application:
  ```bash
  kubectl apply -f argocd/application.yaml
  ```
- [ ] Verify in ArgoCD UI

### Verification
- [ ] ArgoCD UI accessible
- [ ] Application shows as "Synced"
- [ ] Application shows as "Healthy"
- [ ] Resources visible in ArgoCD

### Deliverable
- [ ] ArgoCD URL: http://_______________:_____
- [ ] ArgoCD admin password: _______________
- [ ] Screenshot of synced application
- [ ] ArgoCD files committed to GitHub

---

## 📋 Phase 8: Documentation (1 hour)

### Tasks
- [ ] Update main README.md with:
  - [ ] Your repository URL
  - [ ] Your architecture details
  - [ ] Setup instructions
- [ ] Take screenshots:
  - [ ] Running application
  - [ ] Kubernetes pods
  - [ ] GitHub Actions workflow
  - [ ] ArgoCD dashboard
  - [ ] DockerHub images
- [ ] Add screenshots to `docs/screenshots/` folder
- [ ] Update ARCHITECTURE.md with actual IPs/URLs
- [ ] Create final commit with all documentation

### Verification
- [ ] All documentation complete
- [ ] Screenshots included
- [ ] All URLs and IPs updated

### Deliverable
- [ ] Complete documentation committed
- [ ] README with screenshots
- [ ] Architecture diagram

---

## 🧪 End-to-End Testing

### Test Complete CI/CD Flow

1. [ ] Make a change to application:
   ```bash
   # Edit app/templates/index.html
   # Change title or add text
   ```

2. [ ] Commit and push:
   ```bash
   git add .
   git commit -m "Test: Update homepage"
   git push origin main
   ```

3. [ ] Watch Jenkins pipeline execute

4. [ ] Verify new image on DockerHub

5. [ ] Watch ArgoCD sync

6. [ ] Verify new pods deployed:
   ```bash
   kubectl get pods -n ivolve
   kubectl describe pod POD_NAME -n ivolve
   ```

7. [ ] Access application and verify changes:
   ```bash
   curl http://WORKER_NODE_IP:30080
   ```

### Verification
- [ ] Changes visible in application
- [ ] Zero downtime during deployment
- [ ] All pods healthy

---

## 📊 Final Deliverables Checklist

### GitHub Repository
- [ ] All source code committed
- [ ] Dockerfile
- [ ] Kubernetes manifests
- [ ] Terraform modules
- [ ] Ansible playbooks
- [ ] Jenkins pipeline
- [ ] ArgoCD configuration
- [ ] Complete documentation

### Running Infrastructure
- [ ] VPC with 2 public subnets
- [ ] Jenkins EC2 instance
- [ ] Kubeadm cluster (3 nodes)
- [ ] Application running in cluster
- [ ] CloudWatch monitoring

### CI/CD Pipeline
- [ ] Jenkins pipeline functional
- [ ] ArgoCD auto-sync enabled
- [ ] Complete automation working

### Documentation
- [ ] README.md
- [ ] SETUP.md
- [ ] ARCHITECTURE.md
- [ ] Screenshots
- [ ] Architecture diagrams

---

## 🎯 Success Criteria

- ✅ Application accessible via browser
- ✅ CI/CD pipeline fully automated with GitHub Actions
- ✅ Continuous deployment via ArgoCD
- ✅ Security scanning with Trivy
- ✅ Docker images automatically built and pushed
- ✅ Kubernetes manifests auto-updated
- ✅ Complete documentation

---

## 📞 Troubleshooting Quick Reference

### Can't access application?
```bash
# Check pods
kubectl get pods -n ivolve
kubectl logs POD_NAME -n ivolve

# Check service
kubectl get svc -n ivolve
kubectl describe svc flask-service -n ivolve

# Check security groups (AWS Console)
# Ensure port 30080 is open
```

### Jenkins pipeline failing?
```bash
# Check Jenkins logs
ssh ubuntu@JENKINS_IP
sudo journalctl -u jenkins -f

# Check Docker
docker ps
docker images
```

### GitHub Actions Issues
```bash
# Check workflow logs on GitHub
# Go to Actions tab → Click on failed workflow → View logs

# Check secrets are configured
# Settings → Secrets and variables → Actions

# Re-run failed workflow
# Click "Re-run all jobs" button
```

### ArgoCD not syncing?
```bash
# Check ArgoCD logs
kubectl logs -n argocd deployment/argocd-application-controller

# Manual sync
kubectl patch app flask-app -n argocd --type merge -p '{"operation":{"sync":{}}}'
```

### Terraform errors?
```bash
# Check state
terraform state list

# Refresh state
terraform refresh

# Destroy and recreate if needed
terraform destroy
terraform apply
```

---

## 🎓 Project Completion

Once all checkboxes are complete:

1. [ ] Create final presentation
2. [ ] Prepare demo
3. [ ] Document lessons learned
4. [ ] Submit project deliverables

**Congratulations! You've completed the CloudDevOps Graduation Project! 🎉**
