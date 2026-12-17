# Lab 7: VM Deployment & Azure Monitor Metrics (+ Alert)

> **Objective:** Deploy a VM, chart its **Percentage CPU** in Metrics Explorer, generate CPU load and watch the graph rise, then create an **action group (email)** and a **metric alert (CPU > 70%)**.
> **Level:** Beginner · **Time:** ~30 minutes

## Before you start

- Azure subscription + portal (VM Contributor + Monitoring Contributor — needed to create alert rules/action groups)
- A valid email address you can open (for action-group verification + alert mail)
- SSH client
- Names used:

| Item | Value |
|---|---|
| Resource group | `monitor-lab-rg` |
| VM | `monitor-vm` (Ubuntu, `Standard_B2s` recommended — see note, SSH key, user `azureuser`) |
| Action group | `lab-action-group` |
| Alert rule | `high-cpu-alert` — Percentage CPU **> 70%**, Average over 5 min |

**Key concept:** VM **platform metrics** (CPU, Network In/Out…) are collected by Azure automatically — no agent needed. Metrics can lag a few minutes after boot. An **alert rule** fires when a metric crosses a threshold for the chosen window; an **action group** decides *who gets notified* (here: email).

> ⚠️ Size note: `Standard_B1s` is heavily burstable (CPU credits) — under sustained load its Percentage CPU can plateau low, making the >70% alert hard to trigger. `Standard_B2s` behaves better for this lab; delete the VM right after to control cost.

---

## Steps

### Step 1–2: Deploy the VM
1. Portal → open `monitor-lab-rg` (create if needed, e.g. **Central India**).
2. **Virtual machines → Create**: name `monitor-vm`, image **Ubuntu Server 24.04 LTS**, size `Standard_B2s`, auth **SSH public key** (`azureuser`, generate + download key), inbound **SSH (22)**. Defaults elsewhere → **Review + create**.
3. ✅ VM reaches **Running**. Note the public IP.

### Step 3–5: View CPU metrics
1. Open `monitor-vm` → left menu **Monitoring → Metrics**.
2. Metric: **Percentage CPU** · Aggregation: **Average**.
3. Time range: **Last hour** · Granularity: **1 minute** (chart updates to 1-min points).
   - ✅ Flat near-0% line at first.

### Step 6: Add a second metric
Click **Add metric** on the same chart → **Network In Total** (Average).
✅ Both CPU and Network lines plotted together.

### Step 7: Pin to dashboard (optional but in lab)
Chart toolbar **… → Pin to dashboard** → pin to your default dashboard.
✅ Chart appears on the portal home/dashboard.

### Step 8–9: Generate CPU load on the VM
```bash
chmod 400 monitor-key.pem
ssh -i monitor-key.pem azureuser@<PUBLIC_IP>

# Saturate 1 core (B2s has 2 vCPU — run two, or use the loop below):
yes > /dev/null &
yes > /dev/null &
jobs            # note the job numbers
```
Leave it running ~5 minutes. (Stop anytime with `kill %1 %2` or `pkill yes`.)

### Step 10: Observe the metric rise
Back in the portal Metrics chart → **Refresh** every minute.
✅ **Percentage CPU** climbs sharply during the load. Stop the load:
```bash
pkill yes
```

### Step 11: Create the action group (email)
1. Search **Monitor** (or **Action groups** directly) → **Create action group**:
   - Resource group: `monitor-lab-rg` · Action group name: `lab-action-group` · Display name: `lab-action-group`
2. **Actions** tab → **Add action**: Action type **Email/SMS/Push/Voice** → Action name `lab-email` → Receiver type **Email**, Email: **your email** → **OK**.
3. **Review + create → Create**.
4. ⚠️ Open the verification email Microsoft sends to that address and click **Yes/Confirm** — until verified, alert mails won't be delivered. (It lands in Junk sometimes — check spam.)

### Step 12–13: Create the metric alert rule
1. Open `monitor-vm` → **Monitoring → Alerts → Create → Alert rule**:
   - Scope: `monitor-vm` (pre-filled) · Alert rule name: `high-cpu-alert` · Description: `CPU over 70%`
   - **Condition** tab → **Add condition → Signal**: Dimension/Data source = **Platform metrics**, Signal name **Percentage CPU**
   - Threshold: Operator **Greater than**, Aggregation **Average**, Threshold value **70**, Evaluation **Based on:** `Alert logic` with **Aggregation granularity 1 minute** aggregated over **5 minutes** (i.e. average of last 5 minutes > 70)
   - Period: keep the **5-minute** evaluation window the wizard offers; frequency 1 minute
2. **Actions** tab → **Select action groups** → tick **`lab-action-group`** → OK.
3. **Review + create → Create**.
   - ✅ `high-cpu-alert` appears in the Alerts list with status **Enabled**.

> To actually see the email fire: keep `yes` load running for **>5 minutes** so the 5-minute average stays >70%, then wait for the evaluation email (check spam, and the verification from Step 11 must be done).

---

## Verification checklist

- [ ] `monitor-vm` Running; Metrics shows Percentage CPU data (may take a few minutes after boot)
- [ ] Chart has CPU + a network metric, 1-minute granularity, pinned to dashboard
- [ ] CPU graph visibly rose under `yes` load, fell after `pkill yes`
- [ ] Action group `lab-action-group` created, email receiver **verified**
- [ ] Alert `high-cpu-alert` Enabled, targets `monitor-vm`, linked to the action group

**Lab PASS when:** metrics visible for the VM and the alert rule is Enabled with its action group attached.

## Common errors & fixes

| Error | Fix |
|---|---|
| No metric data | Wait a few minutes after deployment (platform metrics lag), then Refresh. |
| Chart flat despite load | Granularity too coarse — set 1 minute; confirm `yes` still running (`jobs`/`top`). B1s credit cap — use B2s as per note. |
| No alert email | Check Junk/Spam; the action-group receiver email must be **verified** (Step 11). |
| Alert never fires | Load must last longer than the 5-min window with average >70; check threshold/aggregation settings. |
| Can't create alert rule | You need Monitoring Contributor on the RG. |

## Cleanup

Delete `high-cpu-alert` → delete `lab-action-group` → unpin chart from dashboard → delete `monitor-vm` → delete `monitor-lab-rg`:
`az group delete --name monitor-lab-rg --yes --no-wait`
