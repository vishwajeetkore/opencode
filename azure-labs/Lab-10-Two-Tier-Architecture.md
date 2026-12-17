# Lab 10: Azure Two-Tier Architecture with Public & Private VMs

> **Objective:** Build a VNet with a **public web subnet** and a **private app subnet**, put an internet-facing VM in tier 1 and a **no-public-IP** VM in tier 2, prove tier 2 is unreachable from the internet, then reach it via the web VM as a **jump host** over SSH.
> **Level:** Beginner · **Time:** ~30 minutes

## Before you start

- Azure subscription + portal (Network + VM Contributor), SSH client, comfort copying files with `scp`
- **Two key pairs** (one per VM) — the app VM's private key must be copied to the jump host in Step 13
- Names used:

| Item | Value |
|---|---|
| Resource group | `twotier-rg` |
| Virtual network | `twotier-vnet` — `10.0.0.0/16` |
| Web subnet / NSG | `web-subnet` `10.0.1.0/24` / `web-nsg` (Allow 22 + 80 from Any) |
| App subnet / NSG | `app-subnet` `10.0.2.0/24` / `app-nsg` (Allow 22 **from VirtualNetwork tag only**) |
| VMs | `web-vm` (public IP, key `web-key.pem`) · `app-vm` (**Public IP = None**, key `app-key.pem`) — both Ubuntu, `azureuser` |

**Key concept:** Segmentation = one VNet, two subnets, different NSGs. The app VM has **no public IP**, so there is literally no internet route to it. The only way in is *through* `web-vm` (jump host) using its **private IP** (e.g. `10.0.2.4`).

---

## Steps

### Step 1: Resource group
Portal → open `twotier-rg` (create in e.g. **Central India** if missing).

### Step 2: VNet with two subnets
**Virtual networks → Create**: name `twotier-vnet`, address space **`10.0.0.0/16`**. Subnets (remove default): **`web-subnet` `10.0.1.0/24`** and **`app-subnet` `10.0.2.0/24`** → Review + Create.

### Steps 3–4: Web NSG (public: SSH + HTTP from Any)
1. **Network security groups → Create**: `web-nsg`, same RG/region.
2. Inbound rules → Add:
   - `Allow-SSH`, Priority **100**, Source **Any**, Service **SSH**, Allow
   - `Allow-HTTP`, Priority **110**, Source **Any**, Service **HTTP**, Allow

### Steps 5–6: App NSG (private: SSH from VNet only)
1. Create `app-nsg`, same RG/region.
2. Inbound rule → Add:
   - `Allow-SSH-From-VNet`, Priority **100**, Source **VirtualNetwork** (service tag — *not* Any), Port **22**, Allow
   - ✅ No HTTP rule, no Any source. Default deny kills everything else.

### Step 7: Associate NSGs with subnets
1. `twotier-vnet` → Subnets → `web-subnet` → Associated NSG: **`web-nsg`** → Save.
2. `app-subnet` → Associated NSG: **`app-nsg`** → Save.

### Step 8: Deploy the public web VM
**Virtual machines → Create**:
- Basics: RG `twotier-rg`, name **`web-vm`**, image **Ubuntu Server 24.04 LTS**, size `Standard_B1s`, auth **SSH public key**, user `azureuser`, **generate + download key** → save as `web-key.pem`
- Networking tab: Virtual network **existing `twotier-vnet`**, Subnet **`web-subnet`**, Public IP **Create new**; NIC NSG → **None/Basic** (the subnet NSG already applies — don't stack a second NSG), inbound ports: none at wizard (governed by `web-nsg`)
- Review + create. ✅ Running. Note its **public IP** and its private IP (e.g. `10.0.1.4`, on the Overview).

### Step 9: Deploy the private app VM
**Virtual machines → Create** again:
- Basics: name **`app-vm`**, same image/size, auth **SSH public key**, user `azureuser`, **generate + download a DIFFERENT key** → save as `app-key.pem`
- Networking tab: Virtual network **`twotier-vnet`**, Subnet **`app-subnet`**, Public IP: **None** ← the whole point of tier 2, NIC NSG: None/Basic
- Review + create. ✅ Running, **no public IP**. Note its **private IP** (e.g. `10.0.2.4`).

### Step 10: Record IPs
`web-vm` public IP: ____________ · `app-vm` private IP: ____________

### Step 11: Prove app-vm is NOT reachable from the internet
From your laptop:
```bash
ssh -i app-key.pem azureuser@<APP_PRIVATE_IP>    # e.g. 10.0.2.4
```
✅ Expected: **hangs/times out** (10.0.x.x is not routable from the internet, and there's no public IP). This failure is the *desired* result.

### Step 12: SSH to the web VM (jump host)
```bash
chmod 400 web-key.pem app-key.pem
ssh -i web-key.pem azureuser@<WEB_PUBLIC_IP>
```
✅ Ubuntu banner on `web-vm`.

### Step 13: Copy the app key to the jump host
From your **laptop** (open a second terminal; don't disconnect the web-vm session):
```bash
scp -i web-key.pem app-key.pem azureuser@<WEB_PUBLIC_IP>:~/.ssh/app-key.pem
```
Then **in the web-vm session**:
```bash
chmod 400 ~/.ssh/app-key.pem
```

### Step 14: SSH from web-vm → app-vm (private IP)
```bash
ssh -i ~/.ssh/app-key.pem azureuser@<APP_PRIVATE_IP>
```
✅ Logged into `app-vm` from inside the VNet. (Equivalent one-liner from your laptop using ProxyJump: `ssh -i app-key.pem -J azureuser@<WEB_PUBLIC_IP> azureuser@<APP_PRIVATE_IP>` — needs the web key for the jump leg: add `-o IdentityFile=web-key.pem` handling per-leg; the step-by-step copy method above is the lab's intended path.)

### Step 15: Outbound test from the private tier
Inside `app-vm`:
```bash
curl -I https://example.com | head -1     # expect: HTTP/2 200 (headers returned)
exit   # back to web-vm, then exit again
```
✅ Outbound internet works via Azure's default outbound path while inbound stays blocked. (Newer VNets may have default outbound disabled — see Troubleshooting.)

---

## Verification checklist

- [ ] `twotier-vnet` with `web-subnet` + `app-subnet`; NSGs associated to the correct subnets
- [ ] `web-vm` in web-subnet **with** public IP; SSH + HTTP rules work
- [ ] `app-vm` in app-subnet with **no public IP**; NSG allows 22 only from `VirtualNetwork`
- [ ] Direct SSH from laptop to app private IP **timed out** (isolation proven)
- [ ] SSH laptop → web-vm → app-vm succeeded

**Lab PASS when:** private VM unreachable from the internet but reachable over SSH from the public web VM.

## Common errors & fixes

| Error | Fix |
|---|---|
| Web→App SSH fails/times out | App NSG source must be the **VirtualNetwork** service tag; also check key perms `chmod 400` on the jump host. |
| App VM got a public IP | Delete its public IP resource (VM → Networking → dissociate/remove) or recreate with Public IP = **None**. |
| `Permission denied` with copied key | `chmod 400 ~/.ssh/app-key.pem` on web-vm; ensure it's the *app* key, not the web key. |
| `scp` fails | Web VM must be SSH-reachable and the local `app-key.pem` path correct. Test plain `ssh -i web-key.pem` first. |
| No outbound internet from app-vm | New-VNet default outbound may be off: attach a **NAT gateway + public IP** to `app-subnet` (portal: NAT gateway → associate subnet), or enable default outbound on the VNet/subnet setting if offered. Inbound isolation is unaffected either way. |

## Cleanup

Delete both VMs (+ disks/NICs) → web public IP → disassociate + delete `web-nsg`/`app-nsg` → delete `twotier-vnet` → simplest:
`az group delete --name twotier-rg --yes --no-wait`, and delete both local `.pem` keys.
