# Lab 5: VNet Creation & VM Deployment with HTTP/SSH NSG Rules

> **Objective:** Build a VNet + subnet + NSG first, then deploy an Ubuntu VM **into that existing network** so only SSH (22) and HTTP (80) are reachable — everything else stays blocked.
> **Level:** Beginner · **Time:** ~20 minutes

## Before you start

- Azure subscription + portal (Network Contributor + VM Contributor), SSH client
- Names used:

| Item | Value |
|---|---|
| Resource group | `app-rg` |
| Virtual network | `app-vnet` — `10.0.0.0/16` |
| Subnet | `app-subnet` — `10.0.1.0/24` |
| NSG | `app-nsg` — Allow-SSH (100), Allow-HTTP (110) |
| VM | `app-vm` (Ubuntu, `Standard_B1s`, SSH key `azureuser`, new public IP) |

**Key concept:** Build the network first, then place the VM in it. In the VM wizard's **Networking** tab you must explicitly pick the existing VNet/subnet and the existing NSG — otherwise Azure quietly creates a *new* default network.

---

## Steps

### Step 1: Resource group
Sign in, open `app-rg` (create in e.g. **Central India** if missing).

### Step 2–3: Create VNet + subnet
1. **Virtual networks → Create**: name `app-vnet`, address space **`10.0.0.0/16`**.
2. Subnets: remove default if present, add **`app-subnet` = `10.0.1.0/24`** → **Review + Create**.
   - ✅ `app-vnet` created with `app-subnet`.

### Step 4–6: Create NSG with SSH + HTTP rules
1. **Network security groups → Create**: name `app-nsg`, same RG/region.
2. Inbound rules → **Add**:
   - `Allow-SSH`, Priority **100**, Source Any, Service **SSH**, Allow
   - `Allow-HTTP`, Priority **110**, Source Any, Service **HTTP**, Allow
   - ✅ Everything else inbound is denied by the default `DenyAllInBound` (4096).

### Step 7–8: Create the VM into the custom network
1. **Virtual machines → Create**.
2. **Basics:** RG `app-rg`, name `app-vm`, image **Ubuntu Server 24.04 LTS**, size `Standard_B1s`, auth **SSH public key**, username `azureuser`, **generate + download key pair** (save `.pem`).
3. **Networking tab** (the critical part):
   - Virtual network: **Existing → `app-vnet`**
   - Subnet: **`app-subnet`**
   - Public IP: **Create new**
   - NIC network security group: **Advanced → select existing `app-nsg`**
   - Inbound port rules: leave unselected (the NSG above already governs; the wizard's quick ports only apply when it creates a *new* NSG)
4. **Review + create → Create** → wait → **Go to resource**, note the **public IP**.
   - ✅ Networking blade shows virtual network `app-vnet`, subnet `app-subnet`, NSG `app-nsg` with the 100/110 rules.

### Step 9: Test SSH (port 22 — allowed)
```bash
chmod 400 app-vm-key.pem
ssh -i app-vm-key.pem azureuser@<PUBLIC_IP>
```
✅ Connected — Allow-SSH works.

### Step 10–11: Install Nginx and test HTTP (port 80 — allowed)
```bash
sudo apt update && sudo apt install -y nginx
```
On your laptop/browser open **`http://<PUBLIC_IP>`** (explicit `http://`).
✅ Default Nginx page loads — Allow-HTTP works.

### Step 12: Confirm other ports are blocked
From your laptop (not the VM):
```bash
nc -vz -w 5 <PUBLIC_IP> 443     # or:  telnet <PUBLIC_IP> 443
```
✅ Expected: **timeout/refused**. No allow rule = default deny. (SSH/HTTP were permitted explicitly; 443 was never opened.)

---

## Verification checklist

- [ ] `app-vnet` (`10.0.0.0/16`) + `app-subnet` (`10.0.1.0/24`) created
- [ ] `app-nsg` has Allow-SSH (100) + Allow-HTTP (110)
- [ ] `app-vm` deployed **into `app-subnet`**, NSG = `app-nsg`, has public IP
- [ ] SSH on 22 works, HTTP on 80 works, port 443 times out

**Lab PASS when:** VM reachable on 22 and 80, unreachable on other ports.

## Common errors & fixes

| Error | Fix |
|---|---|
| SSH times out | Allow-SSH missing, or a Deny rule has a *lower* priority number. Verify rule 100 exists. |
| HTTP page doesn't load | Nginx not running (`systemctl status nginx`), or Allow-HTTP rule missing. |
| NSG option not visible in wizard | On Networking tab set NIC NSG to **Advanced**, then pick `app-nsg`. |
| VM landed in wrong network | Recreate and explicitly select `app-vnet`/`app-subnet` on the Networking tab. |
| Rules look right but traffic blocked | A second NSG (e.g. created by default at subnet level) may conflict — check both subnet-level and NIC-level NSGs. |

## Cleanup

Delete VM `app-vm` (with disk/NIC) → public IP → `app-nsg` → `app-vnet` → or simply:
`az group delete --name app-rg --yes --no-wait`, and delete the local `.pem` key.
