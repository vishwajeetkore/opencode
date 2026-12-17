# Lab 1: Azure Blob Storage — Create Storage Account, Container, Upload File & Configure Public/Private Access

> **Objective:** Create a storage account and a blob container, upload a file, prove it is **private by default**, make it **publicly readable**, then make it **private again**.
> **Level:** Beginner · **Time:** ~10 minutes

## Before you start

- Azure subscription + portal access (Storage Account Contributor permission)
- One small local file to upload (e.g. `sample.txt`)
- Names used in this lab:

| Item | Value |
|---|---|
| Resource group | `lab-storage-rg` (use the provided/existing one with this name, else create it) |
| Storage account | `labstorage<unique>` — 3–24 chars, **lowercase letters/numbers only, globally unique** e.g. `labstorage4821` |
| Container | `labdata` |
| Blob | `sample.txt` |
| Performance / redundancy | Standard / LRS (cheapest, fine for a lab) |

**Key concept:** A container is a folder. A blob is one file inside it. By default a new container is **Private** — nobody can read it without a key/SAS.

---

## Steps

### Step 1: Sign in to the Azure Portal
1. Open <https://portal.azure.com> and sign in.
2. You see the Azure home page. ✅

### Step 2: Open the resource group
1. In the top search bar type `lab-storage-rg` and open it. (If it doesn't exist: **Create a resource group** → name `lab-storage-rg` → pick a region near you, e.g. **Central India** → Review + create.)

### Step 3–4: Create the storage account
1. Search **Storage accounts** → **Create**.
2. **Basics** tab, fill:
   - Subscription: yours · Resource group: `lab-storage-rg`
   - Storage account name: `labstorage` + random digits, e.g. `labstorage4821` (must be lowercase; if red error "name already taken", add more digits)
   - Region: same as resource group · Performance: **Standard**
   - Redundancy: **Locally-redundant storage (LRS)**
3. Click **Next / Advanced**. Leave secure-transfer etc. at defaults.
4. Click **Next** through Networking/Tags to **Review + create** → **Create**.
5. Wait for "Deployment complete", then **Go to resource**.

### Step 5: Allow anonymous access on the account (do this now, or Step 10 will be greyed out)
1. In the storage account, left menu **Settings → Configuration**.
2. Set **Allow Blob anonymous access** = **Enabled**. Click **Save**.

### Step 6: Create the blob container
1. Left menu **Data storage → Containers** → **+ Container**.
2. Name: `labdata` · Public access level: **Private** → **Create**.
   - ✅ You can now see container `labdata` with access **Private**.

### Step 7: Upload a blob
1. Open container `labdata` → **Upload** → browse and select your `sample.txt` → **Upload**.
2. Refresh — `sample.txt` appears in the blob list with size and last-modified time.

### Step 8: Verify the default private state
1. In the blob list, **right-click `sample.txt` → Copy URL** (or open the blob and copy its URL). Format:
   `https://<youraccount>.blob.core.windows.net/labdata/sample.txt`
2. Open a **new InPrivate/Incognito window**, paste the URL, press Enter.
3. ✅ Expected: an XML error (`ResourceNotFound` / `PublicAccessNotPermitted` / 404). **This proves the blob is private by default.**

### Step 9: Enable anonymous read access
1. Back in the container, click **Change access level**.
2. Select **Blob (public read access for blobs only)** → OK. (Pick **Blob**, not **Container** — Container also lets anyone *list* files.)
   - ✅ Access level now shows **Blob**.

### Step 10: Access the blob publicly
1. In a fresh Incognito window, open the same blob URL again.
2. ✅ Expected: the contents of `sample.txt` display with **no login**. Public read works.

### Step 11: Revoke public access
1. Container → **Change access level** → select **Private** → OK.

### Step 12: Confirm it is private again
1. Open the blob URL in a **new** Incognito window (important: an old tab may show cached content).
2. ✅ Expected: access denied again. Public access successfully revoked.

---

## Verification checklist

- [ ] Storage account exists in `lab-storage-rg`, Standard + LRS
- [ ] Container `labdata` exists, created as Private
- [ ] `sample.txt` uploaded and visible in blob list
- [ ] Blob URL gave error while Private (default state verified)
- [ ] After setting access level to Blob, blob URL opened publicly
- [ ] After setting back to Private, blob URL denied again

**Lab PASS when:** blob is readable while level = Blob, and inaccessible once level = Private.

## Common errors & fixes

| Error | Fix |
|---|---|
| "Storage account name is not available" | Names are global + lowercase, 3–24 chars. Append random digits and retry. |
| "Change access level" greyed out | Step 5 not done — enable *Allow Blob anonymous access* under Settings → Configuration → Save. |
| URL still denied after enabling Blob | Wait ~1 minute for propagation; retry in a fresh Incognito window. |
| URL still opens after setting Private | Browser cache — use a new Incognito window. |
| Tempted to pick "Container" level | That exposes the file *list* too. Lab needs **Blob** only. |

## Cleanup (stop charges)

Portal: delete in order — blob `sample.txt` → container `labdata` → storage account → resource group `lab-storage-rg`.
Or CLI: `az group delete --name lab-storage-rg --yes --no-wait`
