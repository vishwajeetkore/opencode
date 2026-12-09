# DevOps Commands Cheat Sheet

A quick reference of commonly used DevOps commands, grouped by category.

---

## 1. Version Control (Git)

```bash
git clone <repo-url>              # Clone a repository
git status                        # Check working tree status
git add .                         # Stage all changes
git commit -m "message"           # Commit staged changes
git push origin <branch>          # Push to remote
git pull                          # Fetch and merge from remote
git branch -a                     # List all branches
git checkout -b <new-branch>      # Create and switch to new branch
git merge <branch>                # Merge a branch
git log --oneline                 # View commit history
git stash                         # Temporarily save changes
git stash pop                     # Restore stashed changes
```

---

## 2. Containers (Docker)

```bash
docker build -t myimage:tag .     # Build an image
docker run -d -p 8080:80 myimage  # Run a container (detached, port mapping)
docker ps                         # List running containers
docker ps -a                      # List all containers
docker images                     # List images
docker stop <container-id>        # Stop a container
docker rm <container-id>          # Remove a container
docker rmi <image-id>             # Remove an image
docker exec -it <container> bash  # Exec into a running container
docker logs -f <container>        # Follow container logs
docker-compose up -d              # Start services defined in compose file
docker-compose down               # Stop and remove compose services
```

---

## 3. Container Orchestration (Kubernetes / kubectl)

```bash
kubectl get nodes                 # List cluster nodes
kubectl get pods                  # List pods
kubectl get all                   # List all resources
kubectl apply -f manifest.yaml    # Apply a configuration
kubectl delete -f manifest.yaml   # Delete resources from file
kubectl logs -f <pod-name>        # View pod logs
kubectl exec -it <pod> -- bash    # Exec into a pod
kubectl describe pod <pod-name>   # Detailed pod info
kubectl get services              # List services
kubectl scale deployment <name> --replicas=3   # Scale a deployment
kubectl rollout status deployment/<name>       # Check rollout status
kubectl rollout undo deployment/<name>         # Rollback a deployment
```

---

## 4. Configuration Management (Ansible)

```bash
ansible all -i inventory -m ping          # Ping all hosts
ansible-playbook site.yml                 # Run a playbook
ansible-playbook site.yml --check         # Dry run (check mode)
ansible-vault encrypt file.yml            # Encrypt a file
ansible-vault decrypt file.yml            # Decrypt a file
ansible-galaxy install <role>             # Install a role from Galaxy
```

---

## 5. Infrastructure as Code (Terraform)

```bash
terraform init                        # Initialize working directory
terraform plan                        # Show execution plan
terraform apply                       # Apply changes
terraform apply -auto-approve         # Apply without confirmation
terraform destroy                     # Destroy infrastructure
terraform destroy -auto-approve
terraform fmt                         # Format config files
terraform validate                    # Validate configuration
terraform state list                  # List resources in state
terraform output                      # Show output values
```

---

## 6. CI/CD

### GitHub CLI (gh)
```bash
gh workflow run <workflow-id>         # Trigger a workflow
gh run list                           # List recent runs
gh run watch                          # Watch a run until completion
```

### Jenkins CLI (example)
```bash
java -jar jenkins-cli.jar -s http://jenkins:8080 build <job-name>
```

---

## 7. Cloud (AWS CLI)

```bash
aws configure                         # Set up credentials
aws s3 ls                             # List S3 buckets
aws s3 cp file.txt s3://bucket/       # Upload to S3
aws ec2 describe-instances            # List EC2 instances
aws iam list-users                    # List IAM users
aws eks update-kubeconfig --region <region> --name <cluster>
aws ecr get-login-password | docker login ...   # Authenticate to ECR
```

---

## 8. Cloud (Azure CLI)

```bash
az login                              # Log in to Azure
az account list                       # List subscriptions
az group list                         # List resource groups
az aks get-credentials --resource-group <rg> --name <cluster>
az storage blob upload ...            # Upload to blob storage
```

---

## 9. Cloud (Google Cloud / gcloud)

```bash
gcloud auth login                     # Authenticate
gcloud config set project <project-id>
gcloud compute instances list         # List VM instances
gcloud container clusters get-credentials <cluster>
gsutil cp file.txt gs://bucket/       # Upload to Cloud Storage
```

---

## 10. Monitoring / Logging / Helm

```bash
kubectl top nodes                     # Node CPU/memory usage
kubectl top pods                      # Pod CPU/memory usage
helm repo add <name> <url>            # Add Helm repo
helm install <release> <chart>        # Install Helm chart
helm upgrade <release> <chart>        # Upgrade Helm release
helm uninstall <release>              # Uninstall Helm release
```

---

## 11. Networking / Debugging

```bash
curl -I https://example.com           # HTTP headers
telnet <host> <port>                  # Test port connectivity
nc -zv <host> <port>                  # Netcat port scan
dig example.com                       # DNS lookup
nslookup example.com                  # DNS lookup
traceroute example.com                # Network path trace
```

---

## 12. Useful One-Liners

```bash
# Find and kill a process on port 8080 (Linux/Mac)
lsof -ti:8080 | xargs kill -9

# Tail logs from all pods with a label
kubectl logs -l app=myapp -f

# Quick health check
curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/health
```

---

> **Tip:** Replace placeholder values (like `<repo-url>`, `<container-id>`, `<pod-name>`) with your actual values before running any command.
