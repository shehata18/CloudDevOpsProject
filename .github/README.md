# GitHub Actions Workflows

This directory contains GitHub Actions workflows for CI/CD automation.

## Workflows

### 1. CI/CD Pipeline (`ci-cd.yml`)

**Triggers**:
- Push to `main` branch
- Pull requests to `main`
- Manual dispatch

**Jobs**:

#### Build and Push
- Checkout code
- Set up Docker Buildx
- Login to DockerHub
- Build Docker image
- Scan image with Trivy
- Upload security results to GitHub Security
- Push image to DockerHub

#### Update Manifests
- Update Kubernetes deployment with new image tag
- Commit and push changes to repository
- Trigger ArgoCD sync

#### Notify
- Send deployment status notifications

### 2. Docker Build Test (`docker-build-test.yml`)

**Triggers**:
- Pull requests affecting app or docker files
- Manual dispatch

**Purpose**:
- Test Docker builds before merging
- Verify application health endpoint

### 3. Terraform Validation (`terraform-validate.yml`)

**Triggers**:
- Changes to Terraform files
- Manual dispatch

**Purpose**:
- Validate Terraform syntax
- Check formatting
- Ensure configuration is valid

## Required Secrets

Configure these secrets in GitHub repository settings:

### Repository Secrets

1. **DOCKERHUB_USERNAME**
   - Your DockerHub username
   - Used for: Pushing images

2. **DOCKERHUB_TOKEN**
   - DockerHub access token (not password!)
   - Create at: https://hub.docker.com/settings/security
   - Used for: Authentication

3. **GH_PAT** (GitHub Personal Access Token)
   - Classic token with `repo` scope
   - Create at: https://github.com/settings/tokens
   - Used for: Pushing manifest updates

## Setup Instructions

### Step 1: Create DockerHub Token

1. Go to https://hub.docker.com/settings/security
2. Click "New Access Token"
3. Name: `github-actions`
4. Permissions: Read, Write, Delete
5. Copy the token

### Step 2: Create GitHub Personal Access Token

1. Go to https://github.com/settings/tokens
2. Click "Generate new token (classic)"
3. Name: `github-actions-pat`
4. Select scopes: `repo` (all)
5. Click "Generate token"
6. Copy the token

### Step 3: Add Secrets to Repository

1. Go to your repository on GitHub
2. Settings → Secrets and variables → Actions
3. Click "New repository secret"
4. Add each secret:
   - Name: `DOCKERHUB_USERNAME`, Value: your DockerHub username
   - Name: `DOCKERHUB_TOKEN`, Value: your DockerHub token
   - Name: `GH_PAT`, Value: your GitHub PAT

### Step 4: Update Workflow Files

Edit `.github/workflows/ci-cd.yml`:
- Line 11: Update `DOCKERHUB_USERNAME` if using organization

## Workflow Features

### Security Scanning
- Trivy scans for vulnerabilities
- Results uploaded to GitHub Security tab
- Blocks on CRITICAL/HIGH vulnerabilities (configurable)

### Caching
- Docker layer caching with GitHub Actions cache
- Speeds up subsequent builds

### Image Tags
- `latest` - Latest main branch build
- `<run-number>` - Build number (e.g., 42)
- `main-<sha>` - Branch and commit SHA

### Automatic Deployment
- Updates Kubernetes manifests automatically
- ArgoCD detects changes and deploys
- Zero manual intervention needed

## Manual Workflow Dispatch

Run workflows manually:

1. Go to Actions tab
2. Select workflow
3. Click "Run workflow"
4. Choose branch
5. Click "Run workflow"

## Monitoring

### View Workflow Runs
- Go to Actions tab
- Click on workflow name
- View run history and logs

### View Security Alerts
- Go to Security tab
- Click "Code scanning alerts"
- View Trivy scan results

### Deployment Summary
- Each workflow run shows deployment summary
- Image tags, commit info, and status

## Troubleshooting

### Build Fails

**Check**:
- Docker build logs in workflow
- Dockerfile syntax
- Application dependencies

### Push to DockerHub Fails

**Check**:
- DOCKERHUB_USERNAME secret is correct
- DOCKERHUB_TOKEN is valid and not expired
- DockerHub repository exists

### Manifest Update Fails

**Check**:
- GH_PAT has `repo` scope
- Token is not expired
- No branch protection rules blocking push

### Trivy Scan Fails

**Check**:
- Image built successfully
- Trivy can access image
- Network connectivity

## Best Practices

1. **Use Pull Requests**: Test changes before merging
2. **Review Security Alerts**: Check Trivy results regularly
3. **Rotate Tokens**: Update tokens periodically
4. **Monitor Workflows**: Check for failed runs
5. **Use Environments**: Add approval gates for production

## Comparison with Jenkins

### Advantages of GitHub Actions

✅ **No Infrastructure**: No Jenkins server to maintain
✅ **Integrated**: Built into GitHub
✅ **Free**: 2000 minutes/month for private repos
✅ **Scalable**: Automatic scaling
✅ **Secure**: Secrets management built-in
✅ **Fast**: Parallel job execution
✅ **Easy**: YAML-based configuration

### What Changed

| Jenkins | GitHub Actions |
|---------|----------------|
| Jenkinsfile | .github/workflows/*.yml |
| Shared Library | Reusable workflows |
| Jenkins Credentials | GitHub Secrets |
| Jenkins Plugins | GitHub Actions |
| Jenkins Server | GitHub-hosted runners |

## Additional Resources

- [GitHub Actions Documentation](https://docs.github.com/en/actions)
- [Docker Build Push Action](https://github.com/docker/build-push-action)
- [Trivy Action](https://github.com/aquasecurity/trivy-action)
- [GitHub Actions Best Practices](https://docs.github.com/en/actions/learn-github-actions/best-practices-for-github-actions)
