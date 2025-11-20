# CloudDevOps Project - Execution Checklist

## ✅ Pre-Execution Checklist

### Information Gathering
- [ ] AWS Master Node IP: _______________
- [ ] AWS Worker Node 1 IP: _______________
- [ ] AWS Worker Node 2 IP: _______________
- [ ] SSH Key Path: _______________
- [ ] AWS Access Key ID: _______________
- [ ] AWS Secret Access Key: _______________
- [ ] AWS Region: _______________
- [ ] GitHub Username: _______________
- [ ] DockerHub Username: _______________

### Verify Access
- [ ] Can SSH to Kubeadm master node
- [ ] kubectl works from master node
- [ ] All 3 nodes show as "Ready" (`kubectl get nodes`)
- [ ] AWS CLI configured on local machine
- [ ] Git installed and configured
- [ ] Docker installed locally (for testing)

---

## 📋 Phase 1: GitHub Repository (15 mins)

### Tasks
- [ ] Create GitHub repository named "CloudDevOpsProject"
- [ ] Make it public
- [ ] Initialize with README
- [ ] Clone repository locally
- [ ] Copy all files from `CloudDevOpsProject/` to cloned repo
- [ ] Update placeholders in files:
  - [ ] `kubernetes/deployment.yaml` - Line 21: DockerHub username
  - [ ] `jenkins/Jenkinsfile` - Line 7 & 13: DockerHub and GitHub usernames
  - [ ] `argocd/application.yaml` - Line 11: GitHub repo URL
  - [ ] `terraform/terraform.tfvars` - Create from example and update
  - [ ] `ansible/ansible.cfg` - Line 4: SSH key path
- [ ] Commit and push to GitHub

### Verification
```bash
git remote -v
# Should show your GitHub repository
```

### Deliverable
- [ ] GitHub repository URL: _______________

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

## 📋 Phase 4: Terraform Infrastructure (2 hours)

### Tasks
- [ ] Create S3 bucket for Terraform state:
  ```bash
  aws s3 mb s3://clouddevops-tfstate-YOUR_NAME --region us-east-1
  aws s3api put-bucket-versioning --bucket clouddevops-tfstate-YOUR_NAME --versioning-configuration Status=Enabled
  ```
- [ ] Update `terraform/backend.tf` with bucket name
- [ ] Create `terraform/terraform.tfvars` from example
- [ ] Update all variables in `terraform.tfvars`
- [ ] Initialize Terraform:
  ```bash
  cd terraform
  terraform init
  ```
- [ ] Plan infrastructure:
  ```bash
  terraform plan
  ```
- [ ] Review plan output
- [ ] Apply infrastructure:
  ```bash
  terraform apply
  ```
- [ ] Note outputs (Jenkins IP, VPC ID, etc.)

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

## 📋 Phase 5: Ansible Configuration (1.5 hours)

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
- [ ] Access Jenkins UI at http://JENKINS_IP:8080
- [ ] Complete initial setup wizard
- [ ] Install suggested plugins
- [ ] Install additional plugins:
  - [ ] Docker Pipeline
  - [ ] Pipeline: Shared Groovy Libraries
  - [ ] Git
- [ ] Add credentials:
  - [ ] DockerHub (ID: `dockerhub-creds`)
  - [ ] GitHub (ID: `github-creds`)
- [ ] Configure Shared Library:
  - [ ] Manage Jenkins → System
  - [ ] Global Pipeline Libraries
  - [ ] Name: `shared-library`
  - [ ] Default version: `main`
  - [ ] Project Repository: Your GitHub repo URL
- [ ] Create Pipeline job:
  - [ ] New Item → Pipeline
  - [ ] Name: `flask-app-ci`
  - [ ] Pipeline from SCM
  - [ ] Git: Your repo URL
  - [ ] Script Path: `jenkins/Jenkinsfile`
- [ ] Run pipeline (Build Now)
- [ ] Monitor all stages

### Verification
- [ ] Pipeline completes successfully
- [ ] New image pushed to DockerHub
- [ ] Kubernetes manifests updated in Git

### Deliverable
- [ ] Jenkins pipeline screenshot
- [ ] New DockerHub image tag: _______________
- [ ] Jenkins files committed to GitHub

---

## 📋 Phase 7: ArgoCD Setup (1 hour)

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
  - [ ] Jenkins pipeline
  - [ ] ArgoCD dashboard
  - [ ] CloudWatch metrics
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
- ✅ CI/CD pipeline fully automated
- ✅ Infrastructure provisioned via Terraform
- ✅ Configuration managed via Ansible
- ✅ Continuous deployment via ArgoCD
- ✅ Monitoring enabled via CloudWatch
- ✅ Security scanning with Trivy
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
