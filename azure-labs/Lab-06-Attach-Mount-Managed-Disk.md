# Lab 6: Create, Attach & Mount an Azure Managed Disk

> **Objective:** Attach a new 10 GiB data disk to a running Ubuntu VM, partition + format it, mount it at `/datadrive`, make the mount **persistent across reboot** (`/etc/fstab`), and prove data survives a restart.
> **Level:** Beginner · **Time:** ~30 minutes

## Before you start

- A **running Ubuntu VM** with SSH access (use Lab 2's pattern if needed): RG `disk-lab-rg`, VM `disk-lab-vm`, user `azureuser`
- Portal access (Virtual Machine Contributor), basic Linux commands
- New disk: name `lab-data-disk`, **10 GiB**, mount point `/datadrive`

**Key concept:** The portal attachment only makes the raw device appear in Linux (usually `/dev/sdc` — OS disk is `/dev/sda`). You must still partition, format (ext4), mount, and add an `fstab` entry by **UUID** (device names can change; UUIDs don't). Always validate with `mount -a` **before** rebooting, and always include `nofail`.

---

## Steps

### Step 1–2: Open the VM → Disks blade
1. Portal → Virtual machines → `disk-lab-vm` (must be **Running**).
2. Left menu **Disks**. You see the OS disk; Data disks list is empty.

### Step 3–4: Create & attach a new data disk
1. **Data disks → Create and attach a new disk**.
2. Name: `lab-data-disk` · Size: **10 GiB** (Premium SSD P10 is fine) · Leave Host caching at defaults.
3. **Save**. ✅ Deployment succeeds; `lab-data-disk` now listed under Data disks with a LUN assigned.

### Step 5: SSH into the VM
```bash
chmod 400 disk-lab-key.pem
ssh -i disk-lab-key.pem azureuser@<PUBLIC_IP>
```

### Step 6: Identify the new disk
```bash
lsblk
```
✅ Expected: a new **10G** device with no filesystem/mount — typically **`/dev/sdc`**. (If absent: portal attach didn't take — re-check the Disks blade, then `lsblk` again or reboot.)

> All commands below assume the new disk is `/dev/sdc`. **Confirm with `lsblk` first — never partition `/dev/sda` (the OS disk).**

### Step 7: Partition (GPT)
```bash
sudo parted /dev/sdc
```
Inside parted, type one by one:
```
mklabel gpt
mkpart primary ext4 0% 100%
print
quit
```
✅ One partition `/dev/sdc1` spanning the disk. Verify with `lsblk` again.

### Step 8: Format the partition
```bash
sudo mkfs.ext4 /dev/sdc1
```
✅ ext4 filesystem created. (Format the **partition** `sdc1`, not the raw disk; "device busy" means it's already mounted — check `findmnt`.)

### Step 9–10: Create mount point & mount
```bash
sudo mkdir -p /datadrive
sudo mount /dev/sdc1 /datadrive
df -h /datadrive        # expect ~9.8G size, 0% used
sudo chown azureuser:azureuser /datadrive   # so you can write test files
```

### Step 11–12: Make it persistent (UUID + fstab)
```bash
sudo blkid /dev/sdc1    # copy the UUID="...." value
```
Replace `<UUID>` below, then append the entry (exactly one line):
```bash
echo 'UUID=<UUID> /datadrive ext4 defaults,nofail 0 2' | sudo tee -a /etc/fstab
```
**Validate BEFORE rebooting:**
```bash
sudo mount -a && echo OK    # no output + OK = fstab entry is valid
tail -1 /etc/fstab
```

### Step 13: Write a test file
```bash
echo "persistent test" > /datadrive/test.txt
cat /datadrive/test.txt
```

### Step 14–15: Reboot & confirm persistence
```bash
sudo reboot
```
Wait ~30s, SSH back in, then:
```bash
findmnt /datadrive          # mounted?
df -h /datadrive            # capacity shown?
cat /datadrive/test.txt     # "persistent test" still there?
```
✅ Mounted automatically and test file intact → persistence works.

---

## Verification checklist

- [ ] `lab-data-disk` (10 GiB) attached under VM → Disks → Data disks
- [ ] `/dev/sdc1` partition + ext4 format created (`lsblk`/`blkid`)
- [ ] `/datadrive` mounted, ~9.8G in `df -h`
- [ ] `/etc/fstab` entry uses **UUID** + `nofail`; `mount -a` passed
- [ ] After `sudo reboot`: still mounted, `test.txt` present

**Lab PASS when:** disk stays mounted at `/datadrive` after a restart.

## Common errors & fixes

| Error | Fix |
|---|---|
| New disk not in `lsblk` | Confirm attachment saved in portal; re-run `lsblk`, else reboot VM. |
| `mkfs` says device busy | You're formatting the raw disk or it's mounted. Format `/dev/sdc1`; check `findmnt /datadrive`. |
| Mount lost after reboot | fstab must use **UUID** (not `/dev/sdc1`) and include `nofail`. Fix and re-run `mount -a`. |
| VM won't boot after fstab edit | Edit was wrong — use Serial console / rescue to fix `/etc/fstab`. Prevention: `mount -a` test + `nofail` always. |
| Permission denied writing to `/datadrive` | `sudo chown azureuser:azureuser /datadrive` (Step 9). |

## Cleanup

1. Remove the fstab line, then detach safely:
   ```bash
   sudo sed -i '/\/datadrive/d' /etc/fstab
   sudo umount /datadrive
   ```
2. Portal: VM → Disks → detach `lab-data-disk`, then delete the managed disk (or delete the whole RG `disk-lab-rg` when finished).
