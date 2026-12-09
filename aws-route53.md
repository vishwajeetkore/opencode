# AWS Route 53

Amazon Route 53 is AWS's scalable DNS web service. It handles domain registration, DNS routing, and health checking.

## Core Concepts

| Concept | Description |
|---------|-------------|
| **Hosted Zone** | Container for DNS records for a domain (e.g. `example.com`). Can be **public** or **private** (VPC-only). |
| **Record** | A DNS entry in a hosted zone (A, AAAA, CNAME, MX, TXT, NS, SOA, etc.). |
| **Alias Record** | Route 53-specific record that points to AWS resources (ALB, CloudFront, S3, etc.) without a separate IP. |
| **TTL** | Time-to-live (seconds) for caching a record by resolvers. |
| **Health Check** | Monitors an endpoint and marks it healthy/unhealthy for failover routing. |
| **Domain Registration** | Register/transfer domains directly through Route 53. |

## Common Record Types

- `A` – maps a name to an IPv4 address
- `AAAA` – maps a name to an IPv6 address
- `CNAME` – canonical name alias to another DNS name (cannot be used at zone apex)
- `MX` – mail exchange
- `TXT` – text (SPF, DKIM, domain verification)
- `NS` – name servers for the zone
- `SOA` – start of authority

> **Alias vs CNAME:** At the zone apex (`example.com`) use an **Alias** record for AWS resources; CNAME is not allowed at the apex.

## Routing Policies

| Policy | Use case |
|--------|----------|
| **Simple** | Single resource, one record set |
| **Weighted** | Split traffic by percentage (canary, blue/green) |
| **Latency** | Route to the region with lowest latency |
| **Failover** | Active/passive with health checks |
| **Geolocation** | Route by user continent/country |
| **Geoproximity** | Route by geographic distance (with bias) |
| **Multivalue Answer** | Return up to 8 healthy records (simple load balancing) |
| **IP-based** | Route by client IP CIDR |

## Typical Setup Flow

1. Register or transfer a domain (or create a hosted zone for an existing domain).
2. Update the registrar's name servers to the Route 53 NS records.
3. Create records in the hosted zone (Alias to ALB/CloudFront/S3).
4. Attach health checks if using failover or multivalue routing.
5. (Optional) Configure private hosted zones for internal VPC DNS.

## AWS CLI Examples

```bash
# Create a public hosted zone
aws route53 create-hosted-zone \
  --name example.com \
  --caller-reference "$(date +%s)"

# List hosted zones
aws route53 list-hosted-zones --query 'HostedZones[].{Id:Id,Name:Name}' --output table

# List records in a zone
aws route53 list-resource-record-sets \
  --hosted-zone-id Z1234567890ABC \
  --query 'ResourceRecordSets[].[Name,Type,TTL]' --output table
```

### Create an A (Alias) record to an ALB

```json
{
  "Comment": "Alias to Application Load Balancer",
  "Changes": [
    {
      "Action": "CREATE",
      "ResourceRecordSet": {
        "Name": "app.example.com",
        "Type": "A",
        "AliasTarget": {
          "HostedZoneId": "Z35SXDOTRQ7X7K",
          "DNSName": "dualstack.my-alb-1234567890.us-east-1.elb.amazonaws.com",
          "EvaluateTargetHealth": true
        }
      }
    }
  ]
}
```

```bash
aws route53 change-resource-record-sets \
  --hosted-zone-id Z1234567890ABC \
  --change-batch file://alias-record.json
```

### Health check

```bash
aws route53 create-health-check \
  --caller-reference "hc-$(date +%s)" \
  --health-check-config '{
    "Type": "HTTPS",
    "ResourcePath": "/healthz",
    "FullyQualifiedDomainName": "app.example.com",
    "RequestInterval": 30,
    "FailureThreshold": 3
  }'
```

## Private Hosted Zone

```bash
aws route53 create-hosted-zone \
  --name internal.example.com \
  --vpc '{"VPCRegion":"us-east-1","VPCId":"vpc-0123456789abcdef0"}' \
  --caller-reference "$(date +%s)" \
  --hosted-zone-config Comment="Internal DNS",PrivateZone=true
```

## Best Practices

- Use **Alias** records instead of CNAMEs for AWS resources (no cost for alias queries to ALB/CloudFront/S3).
- Set sensible **TTLs** (e.g. 300s) — long TTLs slow failover, short TTLs increase query cost.
- Use **health checks + failover** for high availability across regions.
- Keep **private hosted zones** for internal service discovery.
- Enable **DNS query logging** to CloudWatch for troubleshooting.
- Use **IAM least privilege** — restrict `route53:ChangeResourceRecordSets` to trusted roles.
- Route 53 charges per hosted zone and per query; alias queries to AWS resources are free.

## Common Troubleshooting

- **NXDOMAIN** – record doesn't exist or wrong hosted zone.
- **Propagation delay** – wait for TTL to expire; check with `dig +trace`.
- **CNAME at apex fails** – use an Alias record instead.
- **Health check unhealthy** – verify security groups/firewall allow the checker IPs.
- **Private zone not resolving** – confirm the VPC is associated with the zone.

## Verification

```bash
dig app.example.com +short
dig @ns-123.awsdns-45.com app.example.com A
nslookup app.example.com
```
