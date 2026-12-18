# Day 14: Azure Container Registry (ACR)

**Goal:** Push/pull Docker images to ACR from laptop and pipeline, and pull them into AKS with identity-based auth (no passwords).

## Learn (brief)

- **ACR** = private Azure registry for Docker/OCI images. Registry host: `<name>.azurecr.io`. Repos/tags inside it; supports geo-replication, webhook/build tasks (deprecated in favour of pipelines), retention policies, content trust.
- **Auth methods:**
  - `az acr login` — Azure CLI identity for your laptop/pipeline
  - **Admin user** (simple username/password — enable only for quick labs, disable in prod)
  - **Managed Identity / workload identity** — AKS pulls images with **AcrPull** role, no secrets (production correct way)
  - Service principal for pipelines (legacy) / service connections (Day 12)
- **Image naming:** `<registry>.azurecr.io/<repo>:<tag>` — always tag with git SHA/version, not just `latest`.

## Hands-on task

```bash
# Create registry (Basic is enough for the lab)
az group create -n acr-lab-rg -l centralindia      # reuse an existing RG if provided
az acr create -g acr-lab-rg -n mylabregistry<unique> --sku Basic
# note: mylabregistry<unique>.azurecr.io

az acr login -n mylabregistry<unique>               # docker login via Azure identity

docker build -t mylabregistry<unique>.azurecr.io/myapp:1.0.0 .
docker push mylabregistry<unique>.azurecr.io/myapp:1.0.0
docker pull  mylabregistry<unique>.azurecr.io/myapp:1.0.0   # verify round-trip
az acr repository list -n mylabregistry<unique> -o table
az acr repository show-tags -n mylabregistry<unique> --repository myapp -o table

# Pipeline pull (Day 15): attach AcrPull to the AKS kubelet identity:
az aks update -g acr-lab-rg -n <cluster> --attach-acr mylabregistry<unique>
```

## Remember

```bash
az acr login -n <registry>                    # laptop auth (no password typing)
az acr repository list -n <registry>          # what repos exist?
az acr check-health -n <registry>             # registry OK?
# image ref pattern: <registry>.azurecr.io/<repo>:<tag>
```

## Top interview Q&A

**Q1. What is ACR and why not Docker Hub for prod?**
Private, Azure-integrated registry with RBAC, geo-replication, scanning, and same-VNET/private endpoints — controlled, auditable image distribution vs public Docker Hub.

**Q2. How does AKS pull images without passwords?**
Attach ACR at cluster creation/update → kubelet managed identity gets **AcrPull** role on the registry → nodes pull with token auth automatically.

**Q3. `docker push` gives DENIED — checklist?**
Not logged in (`az acr login`), wrong registry name in tag (`<name>.azurecr.io/...`), insufficient role (AcrPush for push), admin user disabled while using password auth.

**Q4. Tagging strategy?**
Immutable tags: git SHA / semver (`myapp:1.4.2`, `myapp:a1b2c3`). Avoid deploying `latest` — undebuggable and mutable.

**Q5. Geo-replication / premium tier use-cases?**
Multi-region pull latency, private networking (VNET/firewall), higher throughput, content trust signing — choose SKU by region count and network requirements, not default.

## Self-check

- [ ] I created an ACR (Basic) and logged in with `az acr login`
- [ ] I built, tagged, pushed, and pulled an image
- [ ] I listed repos/tags via CLI
- [ ] I can explain AcrPull + managed identity (no-secret pulls)
