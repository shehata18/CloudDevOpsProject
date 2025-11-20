# ArgoCD Setup Guide

## Installation

### 1. Install ArgoCD on Kubeadm Cluster

SSH to your master node and run:

```bash
# Create namespace
kubectl create namespace argocd

# Install ArgoCD
kubectl apply -n argocd -f https://raw.githubusercontent.com/argoproj/argo-cd/stable/manifests/install.yaml

# Wait for pods to be ready
kubectl get pods -n argocd -w
```

### 2. Expose ArgoCD Server

```bash
# Change service type to NodePort
kubectl patch svc argocd-server -n argocd -p '{"spec": {"type": "NodePort"}}'

# Get the NodePort
kubectl get svc argocd-server -n argocd
# Note the port (e.g., 30XXX)
```

### 3. Get Initial Admin Password

```bash
# Get the initial password
kubectl -n argocd get secret argocd-initial-admin-secret -o jsonpath="{.data.password}" | base64 -d; echo
```

### 4. Access ArgoCD UI

Open browser: `http://MASTER_NODE_IP:NODEPORT`

- **Username**: `admin`
- **Password**: (from step 3)

### 5. Install ArgoCD CLI (Optional)

```bash
# Download ArgoCD CLI
curl -sSL -o argocd-linux-amd64 https://github.com/argoproj/argo-cd/releases/latest/download/argocd-linux-amd64
sudo install -m 555 argocd-linux-amd64 /usr/local/bin/argocd
rm argocd-linux-amd64

# Login via CLI
argocd login MASTER_NODE_IP:NODEPORT
```

## Deploy Application

### 1. Update Application Manifest

Edit `application.yaml` and replace:
- `YOUR_USERNAME` with your GitHub username

### 2. Apply Application

```bash
kubectl apply -f argocd/application.yaml
```

### 3. Verify Application

```bash
# Check application status
kubectl get applications -n argocd

# Or use ArgoCD CLI
argocd app list
argocd app get flask-app
```

### 4. View in UI

In ArgoCD UI:
- Click on `flask-app` application
- You should see all Kubernetes resources
- Status should be "Synced" and "Healthy"

## Sync Policies

The application is configured with:

- **Auto-sync**: Automatically syncs when Git changes are detected
- **Self-heal**: Automatically reverts manual changes to cluster
- **Prune**: Automatically deletes resources removed from Git

## Manual Sync

If needed, you can manually sync:

```bash
# Via CLI
argocd app sync flask-app

# Via kubectl
kubectl patch app flask-app -n argocd --type merge -p '{"operation":{"initiatedBy":{"username":"admin"},"sync":{"revision":"HEAD"}}}'
```

## Monitoring

### Check Sync Status

```bash
argocd app get flask-app
```

### View Logs

```bash
# Application logs
kubectl logs -n ivolve -l app=flask-app

# ArgoCD logs
kubectl logs -n argocd deployment/argocd-application-controller
kubectl logs -n argocd deployment/argocd-server
```

## Troubleshooting

### Application Not Syncing

```bash
# Check ArgoCD application controller logs
kubectl logs -n argocd deployment/argocd-application-controller

# Force refresh
argocd app get flask-app --refresh
```

### Authentication Issues

```bash
# Reset admin password
kubectl -n argocd patch secret argocd-secret \
  -p '{"stringData": {"admin.password": "$2a$10$rRyBsGSHK6.uc8fntPwVIuLVHgsAhAX7TcdrqW/RADU0uh7CaChLa","admin.passwordMtime": "'$(date +%FT%T%Z)'"}}'

# Default password is: admin
```

### Repository Connection Issues

```bash
# Test repository connection
argocd repo add https://github.com/YOUR_USERNAME/CloudDevOpsProject.git
```

## Best Practices

1. **Use Git as Single Source of Truth**: All changes should go through Git
2. **Enable Notifications**: Configure Slack/Email notifications for sync failures
3. **Use App of Apps Pattern**: For managing multiple applications
4. **Implement RBAC**: Restrict access based on teams/projects
5. **Monitor Sync Status**: Set up alerts for out-of-sync applications

## Additional Resources

- [ArgoCD Documentation](https://argo-cd.readthedocs.io/)
- [ArgoCD Best Practices](https://argo-cd.readthedocs.io/en/stable/user-guide/best_practices/)
- [GitOps Principles](https://www.gitops.tech/)
