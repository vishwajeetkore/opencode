# Lab 4: Create a Virtual Network & Network Security Groups

> **Objective:** Create a custom VNet with a **public** and a **private** subnet, create an NSG with SSH/HTTP rules, and attach the NSG to the public subnet.
> **Level:** Beginner · **Time:** ~20 minutes

## Before you start

- Azure subscription + portal access (Network Contributor)
- Basic CIDR idea: `10.0.0.0/16` = big network (65,536 addresses); each `/24` subnet inside it = 256 addresses (Azure reserves 5 per subnet, so 251 usable)
- Names used:

| Item | Value |
|---|---|
| Resource group | `lab-network-rg` (provided/existing) |
| Virtual network | `lab-vnet`, address space `10.0.0.0/16` |
| Public subnet | `public-subnet` — `10.0.1.0/24` |
| Private subnet | `private-subnet` — `10.0.2.0/24` |
| Network security group | `lab-nsg` (Allow-SSH priority 100, Allow-HTTP priority 110) |

**Key concept:** NSG rules are evaluated **lowest priority number first**. Every subnet range must fit inside the VNet range and must not overlap another subnet.

---

## Steps

### Step 1: Sign in & open the resource group
Open <https://portal.azure.com>, open `lab-network-rg` (create it in e.g. **Central India** if missing).

### Step 2–5: Create the virtual network
1. Search **Virtual networks → Create**.
2. **Basics:** Resource group `lab-network-rg` · VNet name `lab-vnet` · Region same as RG.
3. **IP addresses** tab — Address space: delete the default `10.0.0.0/16` prefill is fine, confirm it is **`10.0.0.0/16`**.
4. **Subnets:** remove the default subnet if present (trash icon), then **+ subnet** twice:
   - Name `public-subnet`, range `10.0.1.0/24`
   - Name `private-subnet`, range `10.0.2.0/24`
5. **Review + Create → Create**.
   - ✅ `lab-vnet` shows address space `10.0.0.0/16` with both subnets.

### Step 6: Create the NSG
1. Search **Network security groups → Create** → name `lab-nsg`, resource group `lab-network-rg`, same region → **Create**.
   - ✅ It starts with only default rules (deny-all inbound is implicit at priority 4096).

### Step 7: Add inbound rule — SSH (port 22)
In `lab-nsg` → **Settings → Inbound security rules → Add**:
- Name: `Allow-SSH` · Priority: **100** · Source: Any · Service: **SSH** (or Destination port 22/TCP)
- Action: **Allow** → Add

### Step 8: Add inbound rule — HTTP (port 80)
**Add** again:
- Name: `Allow-HTTP` · Priority: **110** · Source: Any · Service: **HTTP** (port 80/TCP)
- Action: **Allow** → Add
- ✅ Both rules listed, priorities 100 and 110, no duplicates.

### Step 9: Associate the NSG with the public subnet
1. Open `lab-vnet` → **Subnets** → click `public-subnet`.
2. **Associated NSG** dropdown → select `lab-nsg` → **Save**.
   - ✅ (Disassociate later if needed from the same page by selecting "None".)
3. Check `private-subnet` → Associated NSG = **None** (as designed — no direct internet inbound).

### Step 10: Review
Open `lab-vnet` → Subnets: `public-subnet` shows `lab-nsg`; open `lab-nsg`: Allow-SSH (100) + Allow-HTTP (110) present.

---

## Verification checklist

- [ ] VNet `lab-vnet` with `10.0.0.0/16`
- [ ] `public-subnet` `10.0.1.0/24` and `private-subnet` `10.0.2.0/24`, no overlap
- [ ] NSG `lab-nsg` with Allow-SSH (100, port 22) and Allow-HTTP (110, port 80)
- [ ] `lab-nsg` associated with `public-subnet` only

**Lab PASS when:** VNet, both subnets, and NSG rules are verified as above.

## Common errors & fixes

| Error | Fix |
|---|---|
| "Subnet address range overlaps" | Subnet must be inside `10.0.0.0/16` and not overlap another subnet. `10.0.1.0/24` and `10.0.2.0/24` are fine; e.g. `10.0.0.0/24` default may clash if you add it twice. |
| Cannot associate NSG with subnet | NSG and VNet must be in the **same region + subscription** (they are, in this lab). |
| Rule has no effect | Lower priority wins — a Deny at 100 beats an Allow at 110. Check ordering. |
| "Priority already in use" | Each rule needs a unique priority, 100–4096. |
| Traffic still blocked after allowing a port | A second NSG on the VM's network interface must *also* allow it — traffic must pass **both** subnet NSG and NIC NSG. |

## Cleanup

Disassociate `lab-nsg` from the subnet → delete `lab-nsg` → delete `lab-vnet` → delete `lab-network-rg` when finished.
`az group delete --name lab-network-rg --yes --no-wait`
