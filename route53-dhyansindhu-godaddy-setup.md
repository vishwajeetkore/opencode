# Route 53 Setup for `dhyansindhu` Domain (Registered at GoDaddy)

Move **DNS hosting** from GoDaddy to AWS Route 53, while the domain
**registration stays at GoDaddy** (you keep renewing it there).

```
Internet user
     │
     ▼
GoDaddy ──► Nameserver delegation only (points to Route 53)
     │
     ▼
AWS Route 53 public hosted zone ──► A / Alias records ──► EC2 / ALB / CloudFront
                                 └─► MX / TXT records ──► Email provider
```

> **Before you start — exact domain check:** confirm the full domain name
> (including TLD, e.g. `.com` / `.in` / `.co.in`) in your GoDaddy account and
> replace `dhyansindhu.com` in this guide with your exact domain everywhere.
> On 14 Dec 2026, public DNS returned no nameserver records for
> `dhyansindhu.com` — if GoDaddy shows a different TLD, use that one.

## Cost

- Route 53 public hosted zone: **$0.50/month** + query charges
- Alias records to ALB/CloudFront/S3 website endpoints: queries free
- Domain registration/renewal: still paid to GoDaddy

## Prerequisites

- AWS account with admin access to Route 53, IAM, EC2
- GoDaddy account login for the domain
- AWS CLI v2 configured (`aws configure`) or AWS Console access

---

## Step 1 — Create a public hosted zone in Route 53

**Console:** Route 53 → Hosted zones → **Create hosted zone** → enter domain
name → type **Public hosted zone** → Create.

**CLI:**

```bash
# Check if a zone already exists (avoid duplicates)
aws route53 list-hosted-zones \
  --query 'HostedZones[].{Id:Id,Name:Name}' --output table

# Create the zone (run only if it does not exist)
aws route53 create-hosted-zone \
  --name dhyansindhu.com \
  --caller-reference "$(date +%s)"
```

Note the **4 NS values** and the **SOA** record from the new zone, e.g.:

```
ns-123.awsdns-45.com
ns-678.awsdns-12.net
ns-901.awsdns-34.org
ns-234.awsdns-56.co.uk
```

You will paste these 4 values in GoDaddy in Step 3. Copy them exactly —
wrong nameservers = website/email down.

## Step 2 — Copy existing GoDaddy DNS records FIRST

After the nameserver change, GoDaddy DNS records are **ignored**.
Before switching, open GoDaddy → domain → **DNS → Manage DNS** and
screenshot/export every record, especially:

| Record type | Why it matters |
|---|---|
| A / CNAME | Current website / server / `www` |
| MX | Email — do not lose these or mail stops |
| TXT | SPF, DKIM, DMARC, domain verification (Google/Microsoft/Zoho) |
| CAA | Certificate restrictions (if any) |

Recreate the needed records in Route 53 (Step 5) **before** switching
nameservers where possible.

## Step 3 — Point GoDaddy nameservers to Route 53

1. Log in to **GoDaddy** → **My Products** → your domain → **DNS**
2. **Manage DNS** → **Nameservers** section → **Change**
3. Choose **Custom nameservers**
4. Delete the default GoDaddy nameservers (`ns01.domaincontrol.com`, etc.)
5. Paste the **4 Route 53 NS values** from Step 1, one per box
6. Save. GoDaddy may warn — confirm the change.

## Step 4 — Wait for delegation and verify

Propagation is usually minutes to a few hours (allow up to 24–48h).

```bash
dig NS dhyansindhu.com +short
dig dhyansindhu.com +short
nslookup dhyansindhu.com
```

The NS answer must show only your 4 Route 53 nameservers.

## Step 5 — Create DNS records in Route 53

Typical records:

| Name | Type | Value | Notes |
|---|---|---|---|
| `@` (blank) | **Alias A** | ALB / CloudFront DNS name | Apex record — CNAME not allowed at apex |
| `www` | Alias A or CNAME | Same target as apex | Redirect/host alias |
| `app` | Alias A | ALB DNS name | Example subdomain |
| `@` | MX | From current GoDaddy/email provider | Copy exactly, keep priorities |
| `@` | TXT | SPF / verification strings | Copy exactly from GoDaddy Step 2 |
| `_dmarc` | TXT | DMARC policy | Copy from GoDaddy if present |

**Example — apex Alias to an ALB** (get ALB DNS name + hosted zone ID from
EC2 → Load Balancers → details):

```json
{
  "Comment": "Apex alias to ALB",
  "Changes": [
    {
      "Action": "CREATE",
      "ResourceRecordSet": {
        "Name": "dhyansindhu.com",
        "Type": "A",
        "AliasTarget": {
          "HostedZoneId": "<ALB_HOSTED_ZONE_ID>",
          "DNSName": "<ALB_DNS_NAME>",
          "EvaluateTargetHealth": true
        }
      }
    }
  ]
}
```

**Example — apex Alias to CloudFront** (CloudFront hosted zone ID is always
`Z2FDTNDATAQYW2`):

```json
{
  "Comment": "Apex alias to CloudFront",
  "Changes": [
    {
      "Action": "CREATE",
      "ResourceRecordSet": {
        "Name": "dhyansindhu.com",
        "Type": "A",
        "AliasTarget": {
          "HostedZoneId": "Z2FDTNDATAQYW2",
          "DNSName": "<DISTRIBUTION_DOMAIN>.cloudfront.net",
          "EvaluateTargetHealth": true
        }
      }
    }
  ]
}
```

Apply a change batch (JSON in `records.json`):

```bash
aws route53 change-resource-record-sets \
  --hosted-zone-id <HOSTED_ZONE_ID> \
  --change-batch file://records.json
```

Use **Alias** records for AWS resources instead of A records with IPs, and
instead of CNAME at the apex. Set TTL around **300** while setting up
(faster propagation when you change things); raise it later.

## Step 6 — HTTPS certificate (ACM)

- ALB HTTPS → ACM certificate must be in the **same region** as the ALB
- CloudFront HTTPS → ACM certificate must be in **us-east-1**
- Request cert for `dhyansindhu.com` **and** `www.dhyansindhu.com`
- Choose DNS validation — ACM auto-creates the validation records in
  Route 53 when this zone is authoritative

## Step 7 — Verify everything

```bash
dig NS dhyansindhu.com +short          # 4 Route 53 nameservers
dig www.dhyansindhu.com +short
dig MX dhyansindhu.com +short          # email still works
dig TXT dhyansindhu.com +short         # SPF/verification intact
curl -I https://dhyansindhu.com        # HTTPS responds
```

Test: website loads, `www` works, and **send/receive a test email** to an
address on the domain before declaring done.

---

## Rollback (if something breaks)

In GoDaddy → Nameservers → switch back to the default GoDaddy nameservers.
Your old GoDaddy DNS records become authoritative again after propagation.
Do this **before** deleting any GoDaddy records if you need a fast revert.

## Troubleshooting

| Problem | Likely cause / fix |
|---|---|
| `NXDOMAIN` | Wrong hosted zone, or nameservers not yet propagated — check `dig NS` |
| Old site still showing | ISP/browser cache — wait for TTL, test with `dig @8.8.8.8` |
| Email stopped | MX/TXT records not copied from GoDaddy (Step 2) — recreate exactly |
| CNAME at apex rejected | Use an **Alias A** record at `@` instead |
| ACM certificate pending | Validation CNAMEs missing — re-check in ACM, ensure zone is authoritative |
| `www` broken, apex works | Missing `www` record — add Alias/CNAME as in Step 5 |

## Quick CLI reference

```bash
# List zones and records
aws route53 list-hosted-zones \
  --query 'HostedZones[].{Id:Id,Name:Name}' --output table
aws route53 list-resource-record-sets --hosted-zone-id <ZONE_ID> \
  --query 'ResourceRecordSets[].[Name,Type,TTL]' --output table

# Apply records
aws route53 change-resource-record-sets \
  --hosted-zone-id <ZONE_ID> --change-batch file://records.json
```

## Final checklist

- [ ] Exact GoDaddy domain/TLD confirmed
- [ ] Public hosted zone created in Route 53
- [ ] Existing GoDaddy A/CNAME/MX/TXT records copied
- [ ] GoDaddy nameservers replaced with the 4 Route 53 NS values
- [ ] `dig NS` shows Route 53 nameservers
- [ ] Apex + `www` Alias records work over HTTPS
- [ ] Email tested (MX/TXT intact)
- [ ] ACM certificate issued for apex + `www`
