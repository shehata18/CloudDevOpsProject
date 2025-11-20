# CloudDevOps Project - Architecture Overview

## System Architecture

```
┌─────────────────────────────────────────────────────────────────────────┐
│                              AWS Cloud                                   │
│                                                                          │
│  ┌────────────────────────────────────────────────────────────────────┐ │
│  │                          VPC (10.0.0.0/16)                         │ │
│  │                                                                    │ │
│  │  ┌──────────────────────┐      ┌──────────────────────┐          │ │
│  │  │  Public Subnet 1     │      │  Public Subnet 2     │          │ │
│  │  │  (10.0.1.0/24)       │      │  (10.0.2.0/24)       │          │ │
│  │  │                      │      │                      │          │ │
│  │  │  ┌────────────────┐  │      │                      │          │ │
│  │  │  │ Jenkins EC2    │  │      │                      │          │ │
│  │  │  │ - Docker       │  │      │                      │          │ │
│  │  │  │ - Jenkins      │  │      │                      │          │ │
│  │  │  │ - Trivy        │  │      │                      │          │ │
│  │  │  └────────────────┘  │      │                      │          │ │
│  │  └──────────────────────┘      └──────────────────────┘          │ │
│  │                                                                    │ │
│  │  ┌──────────────────────────────────────────────────────────────┐ │ │
│  │  │              Internet Gateway                                 │ │ │
│  │  └──────────────────────────────────────────────────────────────┘ │ │
│  └────────────────────────────────────────────────────────────────────┘ │
│                                                                          │
│  ┌────────────────────────────────────────────────────────────────────┐ │
│  │              Existing Kubeadm Cluster (3 EC2 Instances)            │ │
│  │                                                                    │ │
│  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐            │ │
│  │  │ Master Node  │  │ Worker Node 1│  │ Worker Node 2│            │ │
│  │  │              │  │              │  │              │            │ │
│  │  │ - API Server │  │ - Kubelet    │  │ - Kubelet    │            │ │
│  │  │ - Scheduler  │  │ - Pods       │  │ - Pods       │            │ │
│  │  │ - Controller │  │ - Docker     │  │ - Docker     │            │ │
│  │  │ - etcd       │  │              │  │              │            │ │
│  │  │ - ArgoCD     │  │              │  │              │            │ │
│  │  └──────────────┘  └──────────────┘  └──────────────┘            │ │
│  │                                                                    │ │
│  │  Namespace: ivolve                                                 │ │
│  │  ┌──────────────────────────────────────────────────────────────┐ │ │
│  │  │  Flask App Deployment (3 Replicas)                           │ │ │
│  │  │  Service: NodePort (30080)                                    │ │ │
│  │  └──────────────────────────────────────────────────────────────┘ │ │
│  └────────────────────────────────────────────────────────────────────┘ │
│                                                                          │
│  ┌────────────────────────────────────────────────────────────────────┐ │
│  │                    CloudWatch Monitoring                           │ │
│  │  - EC2 Metrics  - CPU/Memory  - Status Checks  - Logs             │ │
│  └────────────────────────────────────────────────────────────────────┘ │
│                                                                          │
│  ┌────────────────────────────────────────────────────────────────────┐ │
│  │              S3 Bucket (Terraform State Backend)                   │ │
│  └────────────────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│                         External Services                                │
│                                                                          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐                  │
│  │   GitHub     │  │  DockerHub   │  │   Developer  │                  │
│  │  Repository  │  │   Registry   │  │   Machine    │                  │
│  └──────────────┘  └──────────────┘  └──────────────┘                  │
└─────────────────────────────────────────────────────────────────────────┘
```

## CI/CD Pipeline Flow

```
┌─────────────────────────────────────────────────────────────────────────┐
│                          CI/CD Pipeline Flow                             │
└─────────────────────────────────────────────────────────────────────────┘

1. Developer Push
   │
   ├─> GitHub Repository (main branch)
   │
   └─> Triggers Jenkins Webhook

2. Jenkins CI Pipeline
   │
   ├─> Stage 1: Checkout Code
   │   └─> Clone from GitHub
   │
   ├─> Stage 2: Build Docker Image
   │   └─> docker build -f docker/Dockerfile
   │
   ├─> Stage 3: Scan Image (Trivy)
   │   └─> Security vulnerability scan
   │
   ├─> Stage 4: Push to DockerHub
   │   └─> docker push username/flask-app:BUILD_NUMBER
   │
   ├─> Stage 5: Delete Local Image
   │   └─> Clean up Jenkins server
   │
   ├─> Stage 6: Update K8s Manifests
   │   └─> Update deployment.yaml with new image tag
   │
   └─> Stage 7: Push Manifests to Git
       └─> Commit and push updated manifests

3. ArgoCD Continuous Deployment
   │
   ├─> Detects Git Changes
   │   └─> Monitors kubernetes/ directory
   │
   ├─> Syncs with Cluster
   │   └─> Applies updated manifests
   │
   ├─> Rolling Update
   │   └─> Deploys new pods with new image
   │
   └─> Health Check
       └─> Verifies application is healthy

4. Application Running
   │
   └─> Accessible via NodePort
       └─> http://WORKER_NODE_IP:30080
```

## Component Interactions

### 1. Infrastructure Layer (Terraform)

**Purpose**: Provision and manage AWS infrastructure

**Components**:
- **Network Module**: VPC, Subnets, IGW, Route Tables, NACL
- **Server Module**: Jenkins EC2, Security Groups, IAM Roles, CloudWatch
- **Backend**: S3 for state storage

**Outputs**:
- VPC ID and Subnet IDs
- Jenkins EC2 public IP
- Security Group IDs

### 2. Configuration Layer (Ansible)

**Purpose**: Configure EC2 instances with required software

**Roles**:
- **Common Role**: Install Git, Docker, Java
- **Jenkins Role**: Install and configure Jenkins

**Inventory**:
- Dynamic AWS EC2 inventory
- Filters by tags (Role: jenkins)

### 3. Continuous Integration (Jenkins)

**Purpose**: Build, test, and push Docker images

**Pipeline Stages**:
1. Checkout code from GitHub
2. Build Docker image
3. Scan for vulnerabilities (Trivy)
4. Push to DockerHub
5. Clean local images
6. Update Kubernetes manifests
7. Push changes to Git

**Shared Library Functions**:
- `buildDockerImage()`
- `scanImageWithTrivy()`
- `pushToDockerHub()`
- `deleteLocalImage()`
- `updateK8sManifests()`
- `pushManifestsToGit()`

### 4. Container Orchestration (Kubernetes)

**Purpose**: Run and manage containerized applications

**Resources**:
- **Namespace**: `ivolve`
- **Deployment**: 3 replicas of Flask app
- **Service**: NodePort on port 30080
- **Probes**: Liveness and readiness checks

**Cluster Setup**:
- 1 Master node (control plane)
- 2 Worker nodes (run workloads)

### 5. Continuous Deployment (ArgoCD)

**Purpose**: Automatically deploy changes to Kubernetes

**Features**:
- **Auto-sync**: Deploys changes automatically
- **Self-heal**: Reverts manual changes
- **Prune**: Removes deleted resources
- **Rollback**: Easy rollback to previous versions

**Monitoring**:
- Sync status
- Application health
- Resource status

## Data Flow

### Code to Production Flow

```
Developer
   ↓
Git Push → GitHub
   ↓
Webhook → Jenkins
   ↓
Build → Docker Image
   ↓
Scan → Trivy
   ↓
Push → DockerHub
   ↓
Update → K8s Manifests
   ↓
Push → GitHub
   ↓
Detect → ArgoCD
   ↓
Sync → Kubernetes Cluster
   ↓
Deploy → Worker Nodes
   ↓
Serve → End Users
```

## Network Architecture

### VPC Design

- **CIDR**: 10.0.0.0/16
- **Subnets**: 2 public subnets in different AZs
- **Internet Access**: Internet Gateway
- **Security**: Network ACLs and Security Groups

### Security Groups

**Jenkins Security Group**:
- Inbound: 22 (SSH), 8080 (Jenkins), 443 (HTTPS)
- Outbound: All traffic

**Kubeadm Cluster** (Existing):
- Inbound: 22 (SSH), 6443 (K8s API), 30080 (NodePort)
- Outbound: All traffic

## Monitoring and Logging

### CloudWatch Integration

**Metrics**:
- CPU utilization
- Memory usage
- Disk I/O
- Network traffic

**Alarms**:
- High CPU (>80%)
- Status check failures

**Logs**:
- Jenkins logs
- Application logs
- System logs

### Kubernetes Monitoring

**Built-in**:
- Pod status
- Resource usage
- Events

**Health Checks**:
- Liveness probes
- Readiness probes

## High Availability

### Application Level

- **3 Replicas**: Ensures availability during updates
- **Rolling Updates**: Zero-downtime deployments
- **Health Checks**: Automatic pod restart on failure

### Infrastructure Level

- **Multi-AZ**: Subnets in different availability zones
- **Auto-healing**: Kubernetes restarts failed pods
- **Load Distribution**: Service distributes traffic across pods

## Security Considerations

### Network Security

- Security Groups with minimal required ports
- Network ACLs for subnet-level filtering
- Private subnets for sensitive workloads (future)

### Application Security

- Container image scanning with Trivy
- Non-root containers
- Resource limits and quotas

### Access Control

- IAM roles for EC2 instances
- Kubernetes RBAC (future enhancement)
- SSH key-based authentication

### Secrets Management

- Jenkins credentials store
- Kubernetes secrets
- Environment variables

## Scalability

### Horizontal Scaling

- Increase replica count in deployment
- Add more worker nodes to cluster
- Use HPA (Horizontal Pod Autoscaler)

### Vertical Scaling

- Increase resource limits
- Upgrade EC2 instance types
- Optimize container images

## Disaster Recovery

### Backup Strategy

- **Terraform State**: Versioned in S3
- **Git Repository**: Source of truth
- **Docker Images**: Stored in DockerHub
- **Kubernetes Manifests**: Version controlled

### Recovery Procedures

1. **Infrastructure**: `terraform apply` from state
2. **Application**: ArgoCD auto-sync from Git
3. **Data**: Restore from backups (if applicable)

## Technology Stack

| Layer | Technology | Purpose |
|-------|-----------|---------|
| **Application** | Flask (Python) | Web application |
| **Containerization** | Docker | Package application |
| **Orchestration** | Kubernetes (Kubeadm) | Manage containers |
| **Infrastructure** | Terraform | Provision AWS resources |
| **Configuration** | Ansible | Configure servers |
| **CI** | Jenkins | Build and test |
| **CD** | ArgoCD | Deploy to cluster |
| **Registry** | DockerHub | Store images |
| **VCS** | GitHub | Source control |
| **Monitoring** | CloudWatch | Metrics and logs |
| **Security** | Trivy | Vulnerability scanning |

## Future Enhancements

1. **Implement HTTPS**: Add SSL/TLS certificates
2. **Add Database**: PostgreSQL or MySQL
3. **Implement Caching**: Redis for performance
4. **Add Monitoring**: Prometheus + Grafana
5. **Implement Logging**: ELK Stack
6. **Add Service Mesh**: Istio for advanced traffic management
7. **Implement GitOps**: Full GitOps workflow
8. **Add Secrets Management**: HashiCorp Vault
9. **Implement Backup**: Velero for K8s backups
10. **Add Testing**: Unit tests, integration tests

## Conclusion

This architecture implements a complete DevOps pipeline with:
- ✅ Infrastructure as Code (Terraform)
- ✅ Configuration Management (Ansible)
- ✅ Containerization (Docker)
- ✅ Orchestration (Kubernetes)
- ✅ Continuous Integration (Jenkins)
- ✅ Continuous Deployment (ArgoCD)
- ✅ Monitoring (CloudWatch)
- ✅ Security (Trivy scanning)

The system is designed to be scalable, maintainable, and follows DevOps best practices.
