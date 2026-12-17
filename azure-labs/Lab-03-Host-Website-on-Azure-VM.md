# Lab 3: Deploy, Connect to an Azure VM & Host a Website (Nginx)

> **Objective:** Deploy an Ubuntu VM, SSH into it, install **Nginx**, publish a simple page, open HTTP port 80, and view the site in a browser.
> **Level:** Beginner · **Time:** ~20 minutes

## Before you start

- Azure subscription + portal, SSH client (same as Lab 2)
- Basic Linux commands (`sudo`, `apt`, `systemctl`, file editing with `cat`/`echo`)
- Names used:

| Item | Value |
|---|---|
| Resource group | `lab-web-rg` |
| VM name | `lab-web-vm` (Ubuntu Server, `Standard_B1s`, SSH key auth, user `azureuser`) |
| Ports open | **22 (SSH)** and **80 (HTTP)** |
| Web server | Nginx, page at `/var/www/html/index.html` |

**Key concept:** The portal NSG is the firewall gate (port 80 must be allowed), Nginx is the software inside the VM that serves the page. Both must be right — open port **and** running Nginx.

---

## Steps

### Step 1–2: Resource group
Sign in to <https://portal.azure.com>. Open `lab-web-rg`, or create it (region e.g. **Central India**).

### Step 3–6: Create the VM with ports 22 + 80
1. **Virtual machines → Create → Azure virtual machine**.
2. **Basics:**
   - Resource group: `lab-web-rg` · VM name: `lab-web-vm`
   - Image: **Ubuntu Server 24.04 LTS** · Size: **Standard_B1s** (fallback `B2s` on quota error)
   - Authentication: **SSH public key** · Username: `azureuser` · **Generate new key pair → Download private key** (save the `.pem`, it downloads once)
   - **Inbound ports: select SSH (22) AND HTTP (80)** ← important, tick both
3. Leave Disks/Networking/Management defaults (public IP created automatically).
4. **Review + create → Create** → wait → **Go to resource**. Note the **Public IP**.

### Step 7: Connect over SSH
```bash
# Linux/macOS
chmod 400 lab-web-key.pem
ssh -i lab-web-key.pem azureuser@<PUBLIC_IP>
```
Windows: restrict the key ACL first (`icacls .\lab-web-key.pem /inheritance:r /grant:r "$env:USERNAME:F"`), or convert to `.ppk` for PuTTY.

### Step 8–10: Install & start Nginx
```bash
sudo apt update
sudo apt install -y nginx
sudo systemctl status nginx    # expect: active (running)
sudo systemctl enable nginx    # start on boot
```
✅ Nginx installs and starts automatically on Ubuntu.

### Step 11: Publish your custom page
```bash
echo '<h1>Welcome to my Azure Web Server</h1>' | sudo tee /var/www/html/index.html
```
Confirm what was written:
```bash
cat /var/www/html/index.html
```

### Step 12: Test locally on the VM first
```bash
curl http://localhost
```
✅ Expected: your `<h1>Welcome to my Azure Web Server</h1>` line. If this works but the browser doesn't, the problem is the NSG/port — not Nginx.

### Step 13: Open it in a browser
1. Open **`http://<PUBLIC_IP>`** — type `http://` explicitly (no TLS certificate in this lab; `https://` will fail).
2. ✅ Expected: page shows **"Welcome to my Azure Web Server"**.

---

## Verification checklist

- [ ] `lab-web-vm` Running with a public IP, in `lab-web-rg`
- [ ] NSG allows inbound **22** and **80** from Any
- [ ] SSH session established
- [ ] `systemctl status nginx` = active (running)
- [ ] `curl http://localhost` on the VM returns the custom page
- [ ] Browser at `http://<PUBLIC_IP>` shows the custom page

**Lab PASS when:** the custom page loads over HTTP from a browser.

## Common errors & fixes

| Error | Fix |
|---|---|
| Browser can't reach site, but `curl localhost` works | NSG port 80 not allowed — VM → Networking → Add inbound rule: port 80, Allow, Any. |
| Browser shows default Nginx "Welcome to nginx!" page | Your file wasn't written/replaced — re-run Step 11, check `cat /var/www/html/index.html`, hard-refresh browser (Ctrl+F5). |
| Browser redirects to HTTPS and fails | Use `http://<PUBLIC_IP>` explicitly — no certificate in this lab. |
| Nginx fails to start | `sudo nginx -t` to test config, fix errors, then `sudo systemctl restart nginx`. |
| SSH refused/times out | VM not Running, or port 22 blocked in NSG. Check both. |

## Cleanup (avoid charges)

Stop the VM from the portal, then delete everything when finished:
`az group delete --name lab-web-rg --yes --no-wait` — and delete the downloaded `.pem` key locally.
