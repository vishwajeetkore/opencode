# Day 17: Terraform (Infrastructure as Code)

**Goal:** Explain the Terraform lifecycle, then provision a simple cloud resource with `init → plan → apply → destroy` using variables and modules.

## Learn (brief)

- **Terraform** (HashiCorp) provisions infrastructure declaratively across clouds (AWS/Azure/GCP) via provider plugins. You write `.tf` files describing *desired end state*; Terraform drives APIs to converge reality to it.
- **Core workflow:** `init` (download providers) → `fmt`/`validate` → `plan` (show diff, no changes) → `apply` (make changes) → `destroy` (remove). **Always read the plan.**
- **State (`terraform.tfstate`):** Terraform's memory of what it manages — *shared workspace truth*, not a backup. Local state breaks teams/collisions; use a **remote backend** (S3/Azure Storage blob + locking) in real projects. Never edit state by hand.
- **Resources** (`aws_instance`, `azurerm_linux_virtual_machine`...), **data sources** (read existing), **variables** (`variable` blocks + `.tfvars`), **outputs**, **modules** (reusable packages of resources — root module calls child modules with inputs).
- **Provider** = plugin speaking one cloud's API; version-pin providers (`required_providers`) for reproducible builds.

## Hands-on task

Provider-agnostic skeleton (works after `az login` for Azure — full Azure version is Day 18):

```bash
mkdir tf-lab && cd tf-lab
cat > main.tf <<'EOF'
terraform {
  required_providers {
    azurerm = { source = "hashicorp/azurerm", version = ">= 3.0" }
  }
}
provider "azurerm" { features {} }

variable "location" { type = string, default = "centralindia" }

resource "azurerm_resource_group" "rg" {
  name     = "tf-lab-rg"
  location = var.location
}
output "rg_name" { value = azurerm_resource_group.rg.name }
EOF

terraform init
terraform fmt -check        # formatting is a CI gate, not cosmetics
terraform validate
terraform plan              # READ the diff: 1 to add
terraform apply -auto-approve   # (type 'yes' interactively without the flag)
terraform output            # print outputs
terraform destroy -auto-approve # cleanup — the interviewer-friendly habit
```

Then refactor the RG into a child module (`modules/rg/` with `main.tf`/`variables.tf`/`outputs.tf`, called from root with inputs) — this refactor *is* the module story interviewers probe.

## Remember

```bash
terraform plan -out=tfplan        # save the reviewed plan...
terraform apply tfplan            # ...and apply exactly that (CI pattern, Day 19)
terraform import <type>.<name> <id>   # bring existing resource under management
terraform state list              # what's in state?
```

## Top interview Q&A

**Q1. Terraform lifecycle commands?**
`init` (providers+backend) → write `.tf` → `fmt`/`validate` → `plan` (diff preview) → `apply` (execute) → `destroy` (teardown). Plan before apply, always.

**Q2. What is state and why remote backend?**
State maps config ↔ real resource IDs. Remote backend (blob/S3 + lock) makes it shared, locked, and survives laptop loss — local state corrupts under concurrent applies.

**Q3. Drift?**
Real resource changed outside Terraform (portal click). Next `plan` shows the diff to reconverge. Fix = import + config, or accept and update config — don't ignore drift silently.

**Q4. Variables vs outputs vs data sources?**
Variables = inputs (tfvars/env/CLI, can be sensitive), outputs = values you export (IPs etc.), data = lookups of pre-existing objects.

**Q5. Modules — why and how?**
Package related resources with inputs/outputs; version them (git tags/registry); root module composes them. Prevents copy-paste `.tf` sprawl across environments.

## Self-check

- [ ] I ran init/plan/apply/output/destroy on a real resource
- [ ] I used at least one variable (no hardcoded region)
- [ ] I refactored into a child module and called it with inputs
- [ ] I can explain state + remote backend + locking in 30 seconds
