# Day 18: Terraform with Azure

**Goal:** Provision a complete Azure stack (RG + VNet/subnet/NSG + Linux VM + public IP) in Terraform, with remote state in Azure Storage.

## Learn (brief)

- **azurerm provider** provisions Azure resources (`azurerm_*`). Auth for you: `az login` (same session Terraform reuses). In pipelines: service principal / OIDC — Day 19.
- **Remote backend on Azure Storage:** `backend "azurerm"` pointing at a storage account/blob container dedicated to state (`tfstate` blob) + **lease locking** = safe team applies.
- **Bootstrap problem:** the state storage must exist *before* `init` with backend. Standard trick: a tiny separate `bootstrap/` config (local state) creating the RG+storage, then root config uses it remotely. Interviewers probe exactly this.
- Structure that scales: `environments/{dev,prod}/main.tf` (thin) → shared `modules/` (network, vm, acr...). One state per environment.

## Hands-on task

```bash
# 0) Bootstrap state storage (run once):
mkdir -p tf-azure/bootstrap && cd tf-azure/bootstrap
cat > main.tf <<'EOF'
terraform { required_providers { azurerm = { source = "hashicorp/azurerm", version = ">= 3.0" } } }
provider "azurerm" { features {} }
resource "azurerm_resource_group" "state" { name = "tfstate-rg", location = "centralindia" }
resource "azurerm_storage_account" "state" {
  name = "tfstate<unique>", resource_group_name = azurerm_resource_group.state.name
  location = azurerm_resource_group.state.location
  account_tier = "Standard", account_replication_type = "LRS"
}
resource "azurerm_storage_container" "state" {
  name = "tfstate", storage_account_name = azurerm_storage_account.state.name
  container_access_type = "private"
}
output "state_rg" { value = azurerm_resource_group.state.name }
EOF
terraform init && terraform apply    # note the storage account name output
cd ..

# 1) Root stack (abbreviated — full version adds azurerm_virtual_network,
#    azurerm_subnet, azurerm_network_security_group(+rules 22/80),
#    azurerm_public_ip, azurerm_network_interface, azurerm_linux_virtual_machine):
cat > main.tf <<'EOF'
terraform {
  required_providers { azurerm = { source = "hashicorp/azurerm", version = ">= 3.0" } }
  backend "azurerm" {
    resource_group_name  = "tfstate-rg"
    storage_account_name = "<STATE_STORAGE_FROM_BOOTSTRAP>"
    container_name       = "tfstate"
    key                  = "dev.terraform.tfstate"
  }
}
provider "azurerm" { features {} }
variable "location" { default = "centralindia" }
variable "admin_username" { default = "azureuser" }
variable "ssh_public_key" { type = string }   # pass via -var or TF_VAR_ssh_public_key

resource "azurerm_resource_group" "app" {
  name = "tf-app-rg", location = var.location
}
# ...network + VM resources here (register every resource so destroy cleans all)...
output "vm_public_ip" { value = azurerm_public_ip.vm.ip_address }
EOF

terraform init                        # now uses remote backend (locking on)
terraform plan -out=tfplan && terraform apply tfplan
ssh -i ~/.ssh/id_rsa azureuser@$(terraform output -raw vm_public_ip)   # if key-based VM
terraform destroy                     # lab cleanup (keep tfstate-rg only if reusing)
```

## Remember

```bash
az login                                   # Terraform reuses this session locally
terraform init -reconfigure               # after backend changes
# State commands interviewers mention: state list / state mv / state rm (careful!) / import
```

## Top interview Q&A

**Q1. Remote backend — what and why both bootstrap?**
Backend `azurerm` stores state blob in Azure Storage with lease locking → team-safe concurrent applies. Bootstrap config (local state) creates that storage first since backend must pre-exist.

**Q2. As a team, two people apply same time — what protects you?**
State locking: Azure blob lease blocks the second apply until the first finishes (safer than local state where both race and corrupt).

**Q3. Sensitive values (passwords/keys) in Terraform?**
Mark variables `sensitive = true`, pass via TF_VAR_/pipeline secret variables, store state in a *private* container (state holds secrets!), inject SSH keys — never commit `.tfvars` with secrets.

**Q4. Multi-environment layout?**
Thin env roots (`environments/dev`, `prod`) each with own backend `key`, calling shared versioned modules with different tfvars (size, counts). One state per env, never shared across prod.

**Q5. `terraform import` use-case on Azure?**
Existing hand-built RG/VM? Import its Azure resource IDs into state, write matching config, `plan` should show no changes → now code-managed instead of portal-managed.

## Self-check

- [ ] Bootstrap created tfstate storage; root `init` used remote backend
- [ ] Full stack applied and VM reachable (output IP + SSH)
- [ ] I passed a variable in (region/key), nothing hardcoded sensitive in Git
- [ ] `terraform destroy` cleaned the app stack
