# Azure Labs — Solved Step-by-Step (Simple & Error-Free Guide)

10 hands-on Azure labs solved one by one. Each file is separate, with **simple brief steps**, exact names from the original lab documents, commands where needed, a verification checklist, common errors & fixes, and cleanup steps.

| # | Lab | You will learn | Time |
|---|---|---|---|
| 1 | [Blob Storage: account, container, public/private access](Lab-01-Blob-Storage.md) | Storage account → container → upload → private/public demo | ~10 min |
| 2 | [Deploy & Connect to an Azure VM (Ubuntu)](Lab-02-Deploy-Connect-Ubuntu-VM.md) | VM creation, SSH key, SSH login | ~10 min |
| 3 | [Host a Website on Azure VM (Nginx)](Lab-03-Host-Website-on-Azure-VM.md) | Ports 22+80, install Nginx, publish page | ~20 min |
| 4 | [Virtual Network & Network Security Groups](Lab-04-VNet-and-NSG.md) | VNet `10.0.0.0/16`, public/private subnets, NSG rules | ~20 min |
| 5 | [VNet + VM Deployment with NSG Rules](Lab-05-VNet-VM-NSG-Rules.md) | VM in custom VNet, allow 22/80, block rest | ~20 min |
| 6 | [Create, Attach & Mount a Managed Disk](Lab-06-Attach-Mount-Managed-Disk.md) | Data disk → partition → ext4 → `/datadrive` → fstab → reboot test | ~30 min |
| 7 | [VM Deployment & Azure Monitor Metrics](Lab-07-VM-Azure-Monitor-Metrics.md) | Metrics Explorer, CPU load, action group, alert >70% | ~30 min |
| 8 | [Azure CLI Setup & Blob/VM Operations](Lab-08-Azure-CLI-Blob-VM-Operations.md) | Install CLI, `az login`, storage + VM from terminal | ~30 min |
| 9 | [Azure SQL Database: create DB & table](Lab-09-Azure-SQL-Database.md) | SQL server, Basic tier, firewall, Query editor, `Students` table | ~30 min |
| 10 | [Two-Tier Architecture (Public + Private VMs)](Lab-10-Two-Tier-Architecture.md) | Web/app subnets, no-public-IP VM, jump host SSH | ~30 min |

## Common prerequisites (all labs)

- Azure subscription with portal access (Contributor on the lab resource group; Monitoring Contributor additionally for Lab 7)
- Internet connection; SSH client on your machine (Lab 2 onwards)
- Use the **same region** inside one lab (examples use **Central India** — change once, keep consistent)
- **Names must be unique where Azure demands it:** storage account and SQL server names are global — append random digits if taken (each guide shows how)

## Order & dependencies

Labs are mostly independent. Lab 6 needs a running Ubuntu VM (create like Lab 2). Lab 10 combines Labs 4+5 ideas. Do them in number order if you're learning.

## Cost safety (important)

Every lab guide ends with **Cleanup**. VMs and SQL servers bill while they exist:
- **Stop/deallocate** VMs when not practising, and **delete the whole resource group** at the end of each lab:
  ```bash
  az group delete --name <resource-group> --yes --no-wait
  ```
- Cheapest lab options are already chosen in the guides (`Standard_B1s/B2s`, Basic SQL tier, LRS storage)

## How to use each file

1. Read **Before you start** (exact names/values) — copy them exactly.
2. Follow the numbered **Steps** top to bottom; each step ends with the expected result ✅.
3. Tick the **Verification checklist** — that is the lab's PASS criteria.
4. If stuck, check **Common errors & fixes** before recreating anything.

---
*Based on the original lab documents (Lab 1–10). Portal UI labels as of 2026; where a lab environment provides a pre-created resource group, use it instead of creating a new one.*
