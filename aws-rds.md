# AWS RDS (Relational Database Service)

Amazon RDS is a managed service for running relational databases in the cloud. AWS handles provisioning, patching, backups, and failover so you can focus on your data.

## Supported Engines

- Amazon Aurora (MySQL- and PostgreSQL-compatible)
- PostgreSQL
- MySQL
- MariaDB
- Oracle
- Microsoft SQL Server

## Core Concepts

| Concept | Description |
|---------|-------------|
| **DB Instance** | A single database server (compute + storage) managed by RDS. |
| **DB Cluster** | Multiple instances sharing storage — used by Aurora and Multi-AZ cluster deployments. |
| **Multi-AZ** | Synchronous standby replica in another AZ for high availability and automatic failover. |
| **Read Replica** | Asynchronous read-only copy for scaling reads (can be cross-region). |
| **Parameter Group** | Engine configuration settings applied to instances/clusters. |
| **Option Group** | Engine-specific features (e.g. Oracle options, SQL Server native backup). |
| **Subnet Group** | Set of subnets (usually private) where RDS can place instances. |
| **Security Group** | Controls network access to the database port. |
| **Automated Backups** | Daily snapshots + transaction logs for point-in-time recovery (PITR). |
| **Manual Snapshot** | User-triggered backup that persists until deleted. |

## Multi-AZ vs Read Replica

| | Multi-AZ | Read Replica |
|--|----------|--------------|
| **Purpose** | High availability / failover | Read scaling |
| **Replication** | Synchronous | Asynchronous |
| **Failover** | Automatic (DNS swap) | Manual promotion |
| **Read traffic** | Not served (standby) | Served |
| **Cross-region** | No (standard) | Yes |

## Storage Types

- **gp3 / gp2** – General purpose SSD (default, balanced price/performance)
- **io1 / io2** – Provisioned IOPS for high-throughput workloads
- **Magnetic** – Legacy, low cost (rarely used)

> Enable **storage autoscaling** to grow automatically when free space runs low.

## Typical Setup Flow

1. Create a **DB subnet group** across private subnets in at least two AZs.
2. Create a **security group** allowing the app tier on the DB port (e.g. 5432 for PostgreSQL).
3. Create the **DB instance/cluster** with Multi-AZ and encryption enabled.
4. Configure **parameter group** and **backup retention**.
5. Store credentials in **AWS Secrets Manager** (never in code).
6. Point the application at the RDS **endpoint**.

## AWS CLI Examples

### Create a PostgreSQL instance (Multi-AZ)

```bash
aws rds create-db-instance \
  --db-instance-identifier prod-db \
  --db-instance-class db.t3.medium \
  --engine postgres \
  --engine-version 15.4 \
  --master-username admin \
  --master-user-password 'UseSecretsManagerInstead!' \
  --allocated-storage 100 \
  --storage-type gp3 \
  --multi-az \
  --storage-encrypted \
  --backup-retention-period 7 \
  --db-subnet-group-name private-db-subnets \
  --vpc-security-group-ids sg-0123456789abcdef0 \
  --no-publicly-accessible
```

### Describe instances

```bash
aws rds describe-db-instances \
  --query 'DBInstances[].{ID:DBInstanceIdentifier,Engine:Engine,Status:DBInstanceStatus,Endpoint:Endpoint.Address}' \
  --output table
```

### Create a read replica

```bash
aws rds create-db-instance-read-replica \
  --db-instance-identifier prod-db-replica \
  --source-db-instance-identifier prod-db \
  --db-instance-class db.t3.medium
```

### Snapshot and restore

```bash
# Manual snapshot
aws rds create-db-snapshot \
  --db-instance-identifier prod-db \
  --db-snapshot-identifier prod-db-snap-$(date +%Y%m%d)

# Restore to a new instance
aws rds restore-db-instance-from-db-snapshot \
  --db-instance-identifier prod-db-restored \
  --db-snapshot-identifier prod-db-snap-20260101
```

### Point-in-time restore

```bash
aws rds restore-db-instance-to-point-in-time \
  --source-db-instance-identifier prod-db \
  --target-db-instance-identifier prod-db-pitr \
  --restore-time 2026-01-01T12:00:00Z
```

### Failover (test Multi-AZ)

```bash
aws rds reboot-db-instance \
  --db-instance-identifier prod-db \
  --force-failover
```

## Aurora Cluster Example

```bash
aws rds create-db-cluster \
  --db-cluster-identifier prod-aurora \
  --engine aurora-postgresql \
  --engine-version 15.4 \
  --master-username admin \
  --master-user-password 'UseSecretsManagerInstead!' \
  --db-subnet-group-name private-db-subnets \
  --vpc-security-group-ids sg-0123456789abcdef0 \
  --storage-encrypted

aws rds create-db-instance \
  --db-instance-identifier prod-aurora-instance-1 \
  --db-instance-class db.r6g.large \
  --engine aurora-postgresql \
  --db-cluster-identifier prod-aurora
```

## Best Practices

- **Never make DB instances publicly accessible** — keep them in private subnets.
- **Enable Multi-AZ** for production high availability.
- **Encrypt at rest** (KMS) and **in transit** (TLS).
- **Store credentials in Secrets Manager** and enable automatic rotation.
- **Automate backups** with a retention period ≥ 7 days (longer for compliance).
- **Test restores regularly** — a backup is only useful if it can be restored.
- **Use Performance Insights** and Enhanced Monitoring for diagnosis.
- **Right-size** instance classes and use Reserved Instances / Savings Plans.
- **Use read replicas** (or Aurora replicas) to offload read traffic.
- **Apply parameter group changes** during maintenance windows.
- **Prefer Aurora** for MySQL/PostgreSQL when you need higher availability, faster failover, and autoscaling storage.

## Cost Tips

- Use **Graviton (r6g/m6g)** instances where possible.
- Stop non-production instances when idle (up to 7 days).
- Prefer **gp3** over io1 unless you need sustained high IOPS.
- Delete unused manual snapshots and old automated backups.
- Consider **Aurora Serverless v2** for variable workloads.

## Common Troubleshooting

| Symptom | Likely cause |
|---------|--------------|
| **Cannot connect** | Security group, public access disabled, subnet route table, or DNS |
| **Connection timeout** | Wrong port, NACL, or instance in a different VPC |
| **Storage full** | Autoscaling disabled or burst balance exhausted |
| **Failover slow** | Large transaction/log backlog, or DNS TTL caching |
| **Replica lag** | Write-heavy workload, undersized replica, or long transactions |
| **Password auth fails** | Wrong master secret, or IAM auth misconfigured |

## Verification

```bash
# Test connectivity (PostgreSQL)
psql "host=prod-db.abc123.us-east-1.rds.amazonaws.com port=5432 dbname=app user=admin sslmode=require"

# Test connectivity (MySQL)
mysql -h prod-db.abc123.us-east-1.rds.amazonaws.com -u admin -p --ssl-mode=REQUIRED
```

## Related AWS Services

- **Secrets Manager** – credential storage and rotation
- **CloudWatch** – metrics, alarms, and logs
- **Performance Insights** – database performance monitoring
- **AWS Backup** – centralized backup management
- **IAM database authentication** – passwordless access tokens
