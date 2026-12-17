# Lab 2: Deploy & Connect to an Azure VM (Ubuntu)

> **Objective:** Create an Ubuntu Linux VM in Azure with SSH-key login, note its public IP, and connect to it from your machine with SSH.
> **Level:** Beginner · **Time:** ~10 minutes

## Before you start

- Azure subscription + portal access (Contributor). **Note from the original lab:** if you cannot create a new resource group, use the provided resource group.
- An SSH client on your local machine (Linux/macOS: built-in `ssh`; Windows: OpenSSH or PuTTY)
- Names used:

| Item | Value |
|---|---|
| Resource group | `lab-rg` (provided one if you can't create new) |
| VM name | `lab-linux-vm` |
| Image | Ubuntu Server (24.04 LTS recommended) |
| Size | `Standard_B1s` (cheapest; if quota/availability error, try `Standard_B2s` or another region) |
| Login | SSH public key, user `azureuser`, key file `lab-linux-key.pem` (downloaded at creation) |

**Key concept:** Azure gives the VM a **Public IP** so the internet can reach it. Port **22/SSH** is opened by a default Network Security Group (NSG). Login is by private key file — there is no password.

---

## Steps

### Step 1: Sign in to the Azure Portal
Open <https://portal.azure.com> and sign in. ✅

### Step 2: Open/create the resource group
Search `lab-rg`. If missing: **Create a resource group** → name `lab-rg`, region e.g. **Central India** → Review + create.

### Step 3–6: Create the virtual machine
1. Search **Virtual machines** → **Create** → **Azure virtual machine**.
2. **Basics** tab:
   - Resource group: `lab-rg`
   - Virtual machine name: `lab-linux-vm`
   - Region: same as resource group
   - Image: **Ubuntu Server 24.04 LTS** (or 22.04 LTS)
   - Size: **Standard_B1s** (click "See all sizes" and search `B1s` if filtered out)
   - Authentication type: **SSH public key**
   - Username: `azureuser`
   - Key pair name: `lab-linux-key` → **Generate new key pair** → **Download private key and create resource**. ⚠️ The `.pem` file downloads **only once** — save it somewhere safe, you cannot download it again.
   - Inbound ports: **SSH (22)** only (default)
3. Leave other tabs (Disks/Networking) at defaults — this creates the OS disk, VNet, NSG and a **public IP** automatically.
4. **Review + create** → **Create**. Deployment takes a few minutes.

### Step 7: Note the public IP
1. When deployment finishes, click **Go to resource**.
2. ✅ VM overview shows Status **Running** and a **Public IP address**. Copy it — you need it next.

### Step 8: Connect over SSH

**Linux / macOS:**
```bash
chmod 400 ~/Downloads/lab-linux-key.pem        # key must not be readable by others
ssh -i ~/Downloads/lab-linux-key.pem azureuser@<PUBLIC_IP>
```
**Windows (OpenSSH):** move the `.pem` to a private folder, then in PowerShell:
```powershell
icacls .\lab-linux-key.pem /inheritance:r /grant:r "$env:USERNAME:F"
ssh -i .\lab-linux-key.pem azureuser@<PUBLIC_IP>
```
(With PuTTY instead: convert `.pem` → `.ppk` in PuTTYgen, then load that key in PuTTY's SSH/Auth page and connect to the IP as `azureuser`.)

✅ Expected: Ubuntu welcome banner (`Welcome to Ubuntu ...`) and a prompt like `azureuser@lab-linux-vm:~$`.

### Step 9: Verify inside the VM
```bash
lsb_release -d      # shows Ubuntu version
hostname            # shows lab-linux-vm
uptime              # VM is running
exit                # disconnect when done
```

---

## Verification checklist

- [ ] `lab-linux-vm` exists in `lab-rg`, status **Running**
- [ ] Public IP assigned; NSG allows inbound **22** from Any (`Networking` blade)
- [ ] SSH login works as `azureuser` with the downloaded key
- [ ] `lsb_release -d` confirms Ubuntu

**Lab PASS when:** VM is Running and an SSH session connects successfully.

## Common errors & fixes

| Error | Fix |
|---|---|
| Deployment fails: quota | Pick a smaller size (`Standard_B1s`/`B2s`) or a region with quota. |
| SSH times out (hangs, then fails) | VM not Running, or NSG blocks 22. Check VM status + Networking blade port 22 rule. |
| `Permissions are too open` / key rejected (Linux) | Run `chmod 400 lab-linux-key.pem`. On Windows, restrict ACL with `icacls` as above. |
| `Permission denied (publickey)` | Wrong user or wrong key. User must be `azureuser`; key must be the one downloaded at creation. Lost key = recreate the VM/access, keys cannot be re-downloaded. |
| No public IP shown | Public IP wasn't created — `Networking → Associate` a new public IP, or attach one from the Networking blade. |

## Cleanup (avoid charges)

1. VM overview → **Stop** (deallocates compute) — or simply delete the resource group when finished:
   `az group delete --name lab-rg --yes --no-wait`
2. Delete the downloaded `lab-linux-key.pem` from your machine after cleanup.
