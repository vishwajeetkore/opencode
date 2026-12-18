# Day 20: IaC Best Practices

**Goal:** Apply the review checklist that separates "Terraform script" from "production IaC" in interviews.

## Learn (brief) — the checklist

1. **Everything in Git** (Terraform/Ansible/K8s YAML) — reviewed via PR like code. No portal snowflakes.
2. **Remote, locked state per environment**; state is sensitive (contains secrets) → private storage, tight access.
3. **Plan before apply; apply the saved plan** in pipelines (Day 19). Manual `apply` on prod = red flag.
4. **Modules, versioned** (git tags/registry); pin provider + module versions; upgrade deliberately.
5. **Small, composable resources**; naming conventions + mandatory **tags** (cost centre, owner, env) on every resource.
6. **Variables typed + validated**, secrets via vault/sensitive vars — never committed `.tfvars` with passwords, never plaintext in playbooks.
7. **CI quality gates:** `fmt -check`, `validate`, `tflint`, security scanning (Checkov/tfsec), plan-comment on PRs.
8. **Drift detection:** scheduled `terraform plan -detailed-exitcode` (nightly pipeline) → drift ticket/alert.
9. **Idempotent, convergent designs**; avoid one-off shell provisioning where a resource/module exists.
10. **Docs + README per module:** usage example, inputs/outputs table, upgrade notes.

## Hands-on task (apply the checklist to Day 18's stack)

```bash
cd tf-azure
terraform fmt -recursive
terraform validate
tflint            # if installed: catches deprecated/provider issues
checkov -d .      # IaC security scan: public ports/open storage flags

# Add cost/owner tags via provider defaults:
# provider "azurerm" { features{}  default_tags { tags = { env="dev", owner="team-x", cost="lab" } } }

# Drift check one-liner (CI version exits 2 on drift):
terraform plan -detailed-exitcode -input=false && echo "no drift" || echo "DRIFT or ERROR"
```

Fix whatever `tflint`/`checkov` flags (likely: NSG 22 open-to-world → restrict source to your IP/VNet; storage public blobs → private).

## Remember — interview one-liners

- "IaC is code: PR review, tests, versioning, rollback = revert commit + apply."
- "State is the memory; backend+lock make it team-safe; drift detection keeps reality honest."
- "Security scanning IaC *before* apply beats auditing breaches after."

## Top interview Q&A

**Q1. Top IaC mistakes you've seen?**
Local state in Git, secrets committed, giant unmodularised files, `apply` from laptops on prod, unpinned provider versions, no drift detection.

**Q2. How do you handle state secrets?**
Private backend container, restricted RBAC, sensitive variables fed from pipeline/Key Vault (Day 19). Treat state like a database dump.

**Q3. Module versioning strategy?**
Semantic tags in Git (`v1.2.0`); env roots pin exact ref; upgrade via PR (plan diff shows impact) — never float `main`/latest in prod.

**Q4. Rollback strategy for IaC?**
Revert the Git commit and re-apply (code is the source of truth). For data-bearing resources, also plan data migration/snapshot restore — code rollback ≠ data rollback.

**Q5. Ansible vs Terraform — when both?**
Terraform provisions cloud objects (VNets, VMs, DBs). Ansible converges *inside* machines (packages, users, app config) where no cloud resource type exists. Pipeline can chain them.

## Self-check

- [ ] My IaC repo passes fmt/validate/tflint/checkov (findings fixed or justified)
- [ ] Remote locked state per env; tags on all resources
- [ ] Saved-plan apply + PR review flow documented
- [ ] Nightly drift-check pipeline exists (or I can write it)
