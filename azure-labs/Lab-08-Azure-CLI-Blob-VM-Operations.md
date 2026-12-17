# Lab 8: Azure CLI Setup & Blob Storage / VM Operations

> **Objective:** Install and sign in to the **Azure CLI**, then do everything from the terminal: create a resource group/storage account/container, upload-list-download a blob, and create-stop-start a VM.
> **Level:** Beginner · **Time:** ~30 minutes

## Before you start

- Azure subscription, admin rights on your machine to install software, a terminal
- **Storage account name is globally unique** — pick one and reuse it in every command below, e.g. replace `YOURSTORAGE12345` with `clilabstorage12345` (change digits if taken)
- Region below: `centralindia` — change to your nearest region consistently

**Novice-proof auth note (blob commands):** `--auth-mode login` needs the *Storage Blob Data Contributor* role, which can take a few minutes to propagate on a fresh subscription. To avoid "AuthorizationPermissionMismatch" delays, this lab uses the account **key** (`--account-key "$ACCOUNT_KEY"`). Key method works immediately.

---

## Steps

### Step 1: Install the Azure CLI
Pick your OS (one option only):

```bash
# Windows (PowerShell, admin):  winget install -e --id Microsoft.AzureCLI
# macOS:                        brew install azure-cli
# Ubuntu/Debian (Linux):
curl -sL https://aka.ms/InstallAzureCLIDeb | sudo bash
```
Close and reopen the terminal after installing.

### Step 2: Verify
```bash
az version
```
✅ JSON output with `"azure-cli": "2.x.x"`.

### Step 3–4: Sign in & set subscription
```bash
az login                                   # browser opens -> sign in
az account list -o table                   # see your subscriptions
az account set --subscription "<SUBSCRIPTION_NAME_OR_ID>"
az account show                            # confirm the active one: "isDefault": true
```

### Step 5: Resource group
```bash
az group create --name cli-lab-rg --location centralindia
```

### Step 6: Storage account (+ grab its key once)
```bash
STORAGE=clilabstorage12345                  # <-- use YOUR unique name everywhere below

az storage account create \
  --name $STORAGE \
  --resource-group cli-lab-rg \
  --location centralindia \
  --sku Standard_LRS \
  --kind StorageV2

ACCOUNT_KEY=$(az storage account keys list --resource-group cli-lab-rg \
  --account-name $STORAGE --query '[0].value' -o tsv)
```

### Step 7: Container
```bash
az storage container create \
  --name labdata \
  --account-name $STORAGE \
  --account-key "$ACCOUNT_KEY"
```
✅ Output shows `"created": true`.

### Step 8–9: Create a local file & upload it
```bash
echo "Hello from Azure CLI - Lab 8" > sample.txt

az storage blob upload \
  --container-name labdata \
  --name sample.txt \
  --file sample.txt \
  --account-name $STORAGE \
  --account-key "$ACCOUNT_KEY"
```
✅ Returns blob properties (contentLength, lastModified, etc.).

### Step 10: List blobs
```bash
az storage blob list --container-name labdata \
  --account-name $STORAGE --account-key "$ACCOUNT_KEY" -o table
```
✅ `sample.txt` listed with size + last-modified time.

### Step 11: Download & verify content matches
```bash
az storage blob download \
  --container-name labdata --name sample.txt \
  --file downloaded.txt \
  --account-name $STORAGE --account-key "$ACCOUNT_KEY"

cat downloaded.txt        # must print: Hello from Azure CLI - Lab 8
```

### Step 12: Create a VM from the CLI
```bash
az vm create \
  --resource-group cli-lab-rg \
  --name cli-vm \
  --image UbuntuLTS \
  --size Standard_B2s \
  --admin-username azureuser \
  --generate-ssh-keys
```
✅ JSON output includes the new **publicIpAddress**. (Keys are generated locally at `~/.ssh/id_rsa`; if quota errors occur, try `Standard_B1s` or another region.)
Useful later:
```bash
VM_IP=$(az vm show -d -g cli-lab-rg -n cli-vm --query publicIps -o tsv)
ssh azureuser@$VM_IP        # uses your generated key automatically
```

### Step 13: List VMs
```bash
az vm list -d -o table     # cli-vm, powerState: VM running
```

### Step 14: Stop (deallocate) — compute charges stop
```bash
az vm deallocate --name cli-vm --resource-group cli-lab-rg
az vm list -d -o table     # powerState: VM deallocated
```
> `deallocate` ≠ shut down inside the guest: the VM is powered off **and** released, so you stop paying for compute. Use this, not just `az vm stop`+leave allocated.

### Step 15: Start it again
```bash
az vm start --name cli-vm --resource-group cli-lab-rg
az vm list -d -o table     # powerState: VM running again
```

---

## Verification checklist

- [ ] `az version` works; `az account show` = your subscription, `isDefault: true`
- [ ] RG `cli-lab-rg` + storage account created via CLI
- [ ] Container `labdata` created (`"created": true`)
- [ ] `sample.txt` uploaded, listed, downloaded — contents match
- [ ] `cli-vm` created, deallocated, and started from CLI (`az vm list -d`)

**Lab PASS when:** blob ops complete and VM lifecycle is controlled entirely from the CLI.

## Common errors & fixes

| Error | Fix |
|---|---|
| `az: command not found` after install | Close/reopen the terminal (new PATH), or reinstall. |
| Storage name taken | Globally unique — append random digits, update `$STORAGE` everywhere. |
| `AuthorizationPermissionMismatch` on blob commands | Role propagation lag with `--auth-mode login`. Use the `--account-key "$ACCOUNT_KEY"` method in this lab (Step 6), or wait a few minutes and retry login mode. |
| VM creation quota error | Smaller size (`Standard_B1s`) or different region. |
| Commands hit wrong subscription | `az account set --subscription "<name-or-id>"` then `az account show` to confirm. |

## Cleanup

```bash
az group delete --name cli-lab-rg --yes          # deletes VM, storage, everything
rm -f sample.txt downloaded.txt                  # local files
```
