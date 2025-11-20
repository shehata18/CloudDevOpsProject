# GitHub Actions Setup Guide

## Why GitHub Actions Instead of Jenkins?

✅ **No Infrastructure**: No Jenkins EC2 server needed
✅ **Free**: 2000 minutes/month for private repos, unlimited for public
✅ **Integrated**: Built into GitHub
✅ **Easy Setup**: Just add workflow files
✅ **Automatic Scaling**: No server maintenance

---

## Quick Setup (30 Minutes)

### Step 1: Setup GitHub Secrets (5 mins)

1. **Create DockerHub Access Token**:
   - Go to https://hub.docker.com/settings/security
   - Click "New Access Token"
   - Name: `github-actions`
   - Permissions: Read, Write, Delete
   - **Copy the token** (you won't see it again!)

2. **Create GitHub Personal Access Token**:
   - Go to https://github.com/settings/tokens
   - Click "Generate new token (classic)"
   - Name: `github-actions-workflow`
   - Select scope: ✅ `repo` (all)
   - Click "Generate token"
   - **Copy the token**

3. **Add Secrets to Your Repository**:
   - Go to your GitHub repository
   - Settings → Secrets and variables → Actions
   - Click "New repository secret"
   
   Add these 3 secrets:
   
   | Name | Value |
   |------|-------|
   | `DOCKERHUB_USERNAME` | Your DockerHub username |
   | `DOCKERHUB_TOKEN` | DockerHub token from step 1 |
   | `GH_PAT` | GitHub token from step 2 |

### Step 2: Push Code to GitHub (5 mins)

```bash
cd c:\Users\shehata\Desktop\ivolve-project\CloudDevOpsProject

git init
git add .
git commit -m "Initial commit with GitHub Actions"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/CloudDevOpsProject.git
git push -u origin main
```

### Step 3: Verify Workflow (5 mins)

1. Go to your repository on GitHub
2. Click "Actions" tab
3. You should see "CI/CD Pipeline" workflow running
4. Click on the running workflow to see progress

### Step 4: Deploy to Kubernetes (15 mins)

Once the workflow completes:

1. **SSH to your Kubeadm master node**:
   ```bash
   ssh -i your-key.pem ubuntu@MASTER_NODE_IP
   ```

2. **Clone your repository**:
   ```bash
   git clone https://github.com/YOUR_USERNAME/CloudDevOpsProject.git
   cd CloudDevOpsProject
   ```

3. **Deploy to cluster**:
   ```bash
   kubectl apply -f kubernetes/namespace.yaml
   kubectl apply -f kubernetes/deployment.yaml
   kubectl apply -f kubernetes/service.yaml
   ```

4. **Verify deployment**:
   ```bash
   kubectl get pods -n ivolve
   kubectl get svc -n ivolve
   ```

5. **Access application**:
   ```bash
   # Get worker node IP
   kubectl get nodes -o wide
   
   # Access app
   curl http://WORKER_NODE_IP:30080
   ```

---

## How It Works

### Workflow Triggers

The CI/CD pipeline runs automatically when:
- You push code to `main` branch
- You create a pull request
- You manually trigger it

### Pipeline Stages

```
1. Checkout Code
   ↓
2. Build Docker Image
   ↓
3. Scan with Trivy (Security)
   ↓
4. Push to DockerHub
   ↓
5. Update Kubernetes Manifests
   ↓
6. Commit Changes (triggers ArgoCD)
```

### What Gets Created

- Docker image: `YOUR_USERNAME/flask-app:BUILD_NUMBER`
- Also tagged as: `YOUR_USERNAME/flask-app:latest`
- Kubernetes manifest updated automatically

---

## Testing the Pipeline

### Make a Change

1. Edit a file:
   ```bash
   # Edit app/templates/index.html
   # Change the title or add text
   ```

2. Commit and push:
   ```bash
   git add .
   git commit -m "Update homepage"
   git push origin main
   ```

3. Watch the magic:
   - Go to Actions tab on GitHub
   - Watch workflow execute
   - New image built and pushed
   - Manifests updated automatically

4. Update your cluster:
   ```bash
   # On master node
   cd CloudDevOpsProject
   git pull
   kubectl apply -f kubernetes/deployment.yaml
   ```

---

## Setup ArgoCD (Optional - Automated Deployment)

If you want fully automated deployment:

1. **Install ArgoCD on master node**:
   ```bash
   kubectl create namespace argocd
   kubectl apply -n argocd -f https://raw.githubusercontent.com/argoproj/argo-cd/stable/manifests/install.yaml
   ```

2. **Expose ArgoCD**:
   ```bash
   kubectl patch svc argocd-server -n argocd -p '{"spec": {"type": "NodePort"}}'
   kubectl get svc argocd-server -n argocd
   ```

3. **Get password**:
   ```bash
   kubectl -n argocd get secret argocd-initial-admin-secret -o jsonpath="{.data.password}" | base64 -d
   ```

4. **Update and apply ArgoCD app**:
   ```bash
   # Edit argocd/application.yaml - update repo URL
   kubectl apply -f argocd/application.yaml
   ```

Now ArgoCD will automatically deploy changes!

---

## Monitoring

### View Workflow Runs
- GitHub → Actions tab
- Click on any workflow run
- View logs and status

### View Security Scans
- GitHub → Security tab
- Code scanning alerts
- View Trivy vulnerability reports

### View Docker Images
- DockerHub → Your repository
- See all tagged images
- View image details

---

## Troubleshooting

### Workflow Fails at "Push to DockerHub"

**Problem**: Authentication failed

**Solution**:
```bash
# Check secrets are set correctly
# Go to Settings → Secrets → Actions
# Verify DOCKERHUB_USERNAME and DOCKERHUB_TOKEN exist
```

### Workflow Fails at "Update Manifests"

**Problem**: Can't push to repository

**Solution**:
```bash
# Check GH_PAT secret
# Ensure token has 'repo' scope
# Token should not be expired
```

### Image Not Pulling in Kubernetes

**Problem**: ImagePullBackOff error

**Solution**:
```bash
# Check image name in deployment.yaml
kubectl describe pod POD_NAME -n ivolve

# Verify image exists on DockerHub
# Make sure image is public or add imagePullSecrets
```

### Can't Access Application

**Problem**: NodePort not accessible

**Solution**:
```bash
# Check AWS security group
# Ensure port 30080 is open
# Inbound rule: TCP 30080 from 0.0.0.0/0

# Check service
kubectl get svc -n ivolve
kubectl describe svc flask-service -n ivolve
```

---

## Workflow Files

### Main CI/CD Pipeline
`.github/workflows/ci-cd.yml`
- Builds and pushes Docker images
- Scans for vulnerabilities
- Updates Kubernetes manifests

### Docker Build Test
`.github/workflows/docker-build-test.yml`
- Tests Docker builds on PRs
- Validates application health

### Terraform Validation
`.github/workflows/terraform-validate.yml`
- Validates Terraform syntax
- Checks formatting

---

## Comparison: Jenkins vs GitHub Actions

| Feature | Jenkins | GitHub Actions |
|---------|---------|----------------|
| **Infrastructure** | Need EC2 server | None needed |
| **Cost** | EC2 costs | Free (public repos) |
| **Setup Time** | 2-3 hours | 30 minutes |
| **Maintenance** | Regular updates | Managed by GitHub |
| **Scaling** | Manual | Automatic |
| **Integration** | Plugins needed | Native |
| **Security** | Self-managed | GitHub-managed |

---

## Next Steps

1. ✅ Setup GitHub secrets
2. ✅ Push code to GitHub
3. ✅ Watch workflow run
4. ✅ Deploy to Kubernetes
5. ✅ Test the application
6. ✅ (Optional) Setup ArgoCD
7. ✅ Make changes and test CI/CD

---

## Resources

- [GitHub Actions Docs](https://docs.github.com/en/actions)
- [Workflow Syntax](https://docs.github.com/en/actions/reference/workflow-syntax-for-github-actions)
- [Docker Build Action](https://github.com/docker/build-push-action)
- [Trivy Action](https://github.com/aquasecurity/trivy-action)

---

## Summary

**What You Need**:
- GitHub repository
- DockerHub account
- 3 secrets configured

**What You Get**:
- Automated builds on every push
- Security scanning with Trivy
- Automatic Docker image publishing
- Updated Kubernetes manifests
- No infrastructure to maintain!

**Total Setup Time**: ~30 minutes
**Monthly Cost**: $0 (for public repos)

🚀 **You're ready to go!**
