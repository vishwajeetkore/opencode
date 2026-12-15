# 🌐 Extended DevOps Commands: Linux, EKS & Networking

## 🖥️ Linux System Administration

### Package Management
```bash
# Ubuntu/Debian
<co>apt update && apt upgrade</co: 16:[0]>          # Update all packages
<co>apt install package-name</co: 16:[0]>          # Install package
<co>apt remove package-name</co: 16:[0]>          # Remove package
<co>apt purge package-name</co: 16:[0]>           # Remove + config files

# CentOS/RHEL
<co>yum update</co: 16:[0]>                        # Update all packages
<co>yum install package-name</co: 16:[0]>        # Install package
<co>yum remove package-name</co: 16:[0]>         # Remove package
<co>dnf update</co: 16:[0]>                         # Modern dnf alternative

# Arch Linux
<co>pacman -Syu</co: 16:[0]>                      # Update system
<co>pacman -S package-name</co: 16:[0]>           # Install package
<co>pacman -R package-name</co: 16:[0]>           # Remove package
```

### System Monitoring
```bash
# CPU/Memory/Disk
<co>top</co: 16:[0]>                                 # Interactive process monitor
<co>htop</co: 16:[0]>                                # Better process monitor
<co>free -h</co: 16:[0]>                             # Memory usage
<co>df -h</co: 16:[0]>                              # Disk usage
<co>iostat -x 1</co: 16:[0]>                         # I/O statistics
<co>vmstat 1</co: 16:[0]>                            # Memory/I/O stats

# Network monitoring
<co>iftop</co: 16:[0]>                               # Network interface usage
<co>netstat -tuln</co: 16:[0]>                       # Listening ports
<co>ss -tuln</co: 16:[0]>                            # Modern netstat replacement
<co>nethogs</co: 16:[0]>                             # Network usage by process

# System logs
<co>journalctl -u service-name</co: 16:[0]>         # View service logs
<co>journalctl -f</co: 16:[0]>                        # Follow logs
<co>tail -f /var/log/app.log</co: 16:[0]>            # Follow custom log
```

### User & Permission Management
```bash
# User management
<co>adduser username</co: 16:[0]>                   # Create user
<co>deluser username</co: 16:[0]>                   # Delete user
<co>usermod -aG group username</co: 16:[0]>         # Add user to group
<co>passwd username</co: 16:[0]>                     # Change password

# File permissions
<co>chmod 755 file</co: 16:[0]>                      # Set permissions
<co>chown user:group file</co: 16:[0]>              # Change owner
<co>chmod +x script.sh</co: 16:[0]>                 # Make executable
<co>chmod 600 private-file</co: 16:[0]>             # Set private
```

### Services Management
```bash
# Systemd services
<co>systemctl status service-name</co: 16:[0]>      # Check service status
<co>systemctl start service-name</co: 16:[0]>       # Start service
<co>systemctl stop service-name</co: 16:[0]>       # Stop service
<co>systemctl restart service-name</co: 16:[0]>    # Restart service
<co>systemctl enable service-name</co: 16:[0]>     # Enable on boot
<co>systemctl disable service-name</co: 16:[0]>    # Disable on boot

# Legacy init systems
<co>service service-name start</co: 16:[0]>         # Start service
<co>service service-name status</co: 16:[0]>       # Check status
```

## ☁️ AWS EKS (Elastic Kubernetes Service)

### EKS Cluster Operations
```bash
# Install eksctl
<co>curl -LO https://github.com/weaveworks/eksctl/releases/latest/download/eksctl_linux_amd64.tar.gz</co: 16:[0]>
<co>tar -xzf eksctl_linux_amd64.tar.gz -C /tmp</co: 16:[0]>
<co>sudo mv /tmp/eksctl /usr/local/bin</co: 16:[0]>

# Create EKS cluster
<co>eksctl create cluster \
  --name my-eks-cluster \
  --region us-west-2 \
  --node-type t3.medium \
  --nodes 3 \
  --managed</co: 16:[0]>

# Get cluster info
<co>eksctl get clusters</co: 16:[0]>
<co>aws eks describe-cluster --name my-eks-cluster</co: 16:[0]>

# Delete cluster
<co>eksctl delete cluster --name my-eks-cluster --region us-west-2</co: 16:[0]>
```

### kubectl Operations
```bash
# Get cluster info
<co>kubectl get nodes</co: 16:[0]>
<co>kubectl get pods -A</co: 16:[0]>
<co>kubectl get svc -A</co: 16:[0]>
<co>kubectl get deployment -A</co: 16:[0]>

# Pod management
<co>kubectl describe pod pod-name</co: 16:[0]>
<co>kubectl logs pod-name</co: 16:[0]>
<co>kubectl exec -it pod-name -- bash</co: 16:[0]>
<co>kubectl delete pod pod-name</co: 16:[0]>

# Deployment management
<co>kubectl rollout status deployment/app</co: 16:[0]>
<co>kubectl rollout restart deployment/app</co: 16:[0]>
<co>kubectl scale deployment/app --replicas=3</co: 16:[0]>

# Service operations
<co>kubectl expose deployment/app --port=80 --type=LoadBalancer</co: 16:[0]>
<co>kubectl get svc app-service</co: 16:[0]>
```

### EKS Node Groups
```bash
# Create node group
<co>eksctl create node-group \
  --cluster my-eks-cluster \
  --region us-west-2 \
  --name node-group-1 \
  --node-type t3.medium \
  --nodes 2</co: 16:[0]>

# Get node groups
<co>eksctl get node-groups --cluster my-eks-cluster</co: 16:[0]>

# Delete node group
<co>eksctl delete node-group --cluster my-eks-cluster --name node-group-1</co: 16:[0]>
```

### EKS IAM & Security
```bash
# Create IAM role for service account
<co>eksctl utils associate-iam-oidc-provider \
  --region us-west-2 \
  --cluster my-eks-cluster \
  --approve</co: 16:[0]>

# Create service account with IAM role
<co>eksctl create iamserviceaccount \
  --region us-west-2 \
  --cluster my-eks-cluster \
  --name app-sa \
  --namespace default \
  --attach-policy-file policy.json</co: 16:[0]>
```

## 🌐 Networking Commands

### Linux Network Configuration
```bash
# Check network interfaces
<co>ip addr show</co: 16:[0]>                         # Show IP addresses
<co>ip link show</co: 16:[0]>                         # Show interface status
<co>ifconfig</co: 16:[0]>                            # Legacy interface config

# Network troubleshooting
<co>ping -c 4 google.com</co: 16:[0]>                # Test connectivity
<co>traceroute google.com</co: 16:[0]>                # Trace route
<co>netstat -i</co: 16:[0]>                          # Interface statistics
<co>ss -s</co: 16:[0]>                               # Socket statistics

# DNS resolution
<co>nslookup google.com</co: 16:[0]>                 # DNS lookup
<co>dig google.com</co: 16:[0]>                      # Advanced DNS
<co>host google.com</co: 16:[0]>                     # Host lookup
```

### VPC & Network Services
```bash
# AWS VPC operations
<co>aws ec2 create-vpc --cidr-block 10.0.0.0/16</co: 16:[0]>
<co>aws ec2 create-subnet --vpc-id vpc-xxx --cidr-block 10.1.0.0/24</co: 16:[0]>
<co>aws ec2 create-security-group --group-name my-sg --description "My SG" --vpc-id vpc-xxx</co: 16:[0]>

# Route tables
<co>aws ec2 create-route-table --vpc-id vpc-xxx</co: 16:[0]>
<co>aws ec2 associate-route-table --route-table-id rtb-xxx --subnet-id subnet-xxx</co: 16:[0]>

# Internet Gateway
<co>aws ec2 create-internet-gateway --dry-run</co: 16:[0]>
<co>aws ec2 attach-internet-gateway --internet-gateway-id igw-xxx --vpc-id vpc-xxx</co: 16:[0]>
```

### Load Balancers
```bash
# Application Load Balancer
<co>aws elbv2 create-load-balancer --name app-lb --subnets subnet-xxx,subnet-yyy --security-groups sg-xxx --scheme internet-facing</co: 16:[0]>

# Target Group
<co>aws elbv2 create-target-group --name app-tg --protocol HTTP --port 80 --vpc-id vpc-xxx --health-check-protocol HTTP --health-check-path /</co: 16:[0]>

# Listener
<co>aws elbv2 create-listener --load-balancer-arn arn:aws:elasticloadbalancing:us-west-2:123456789012:loadbalancer/app-lb/1a2b3c4d5e6f7g8h --protocol HTTP --port 80 --default-actions Type=forward,TargetGroupArn=arn:aws:elasticloadbalancing:us-west-2:123456789012:targetgroup/app-tg/9a8b7c6d5e4f3g2h</co: 16:[0]>
```

### Network Diagnostics
```bash
# Connectivity testing
<co>nc -zv host port</co: 16:[0]>                    # Test TCP connection
<co>curl -v http://host:port/path</co: 16:[0]>        # Test HTTP
<co>telnet host port</co: 16:[0]>                   # Test telnet

# Packet capture
<co>tcpdump -i any -w capture.pcap</co: 16:[0]>     # Capture packets
<co>tcpdump -r capture.pcap -n</co: 16:[0]>          # Read capture

# Route testing
<co>ip route get 1.1.1.1</co: 16:[0]>                # Test routing
<co>traceroute -T -p 53 8.8.8.8</co: 16:[0]>          # Trace with TCP
```

## 🔧 Additional DevOps Tools

### SSH & Remote Access
```bash
# SSH key management
<co>ssh-keygen -t rsa -b 4096 -C "dev@machine"</co: 16:[0]>
<co>ssh-copy-id user@remote-host</co: 16:[0]>       # Copy key to remote
<co>ssh user@remote-host "command"</co: 16:[0]>    # Execute remote command

# SSH tunneling
<co>ssh -L 8080:localhost:80 user@host</co: 16:[0]>  # Local tunnel
<co>ssh -R 8080:localhost:80 user@host</co: 16:[0]>  # Remote tunnel
```

### File Transfer
```bash
# SCP/SFTP
<co>scp file user@host:/path/to/destination</co: 16:[0]>
<co>sftp user@host</co: 16:[0]>                     # Interactive transfer

# Rsync for efficient sync
<co>rsync -av --progress source/ dest</co: 16:[0]>
<co>rsync -avz --exclude=.git source/ user@host:/path</co: 16:[0]>
```

### System Backup & Recovery
```bash
# Create backup
<co>tar -czf backup.tar.gz /path/to/backup</co: 16:[0]>
<co>rsync -av --delete source/ backup</co: 16:[0]>

# Restore backup
<co>tar -xzf backup.tar.gz -C /path/to/restore</co: 16:[0]>
```

*This extended guide covers Linux system administration, AWS EKS operations, and comprehensive networking commands for DevOps professionals.*

---

## 📂 Files Updated:
- <co>`devops-commands.md` (existing guide)</co: 24:[0]>
- <co>`devops-commands-extended.md` (new extended guide)</co: 24:[0]>

Both files are now in your GitHub repository!