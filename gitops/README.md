# GitOps — Product (Production-Simple)

A minimal, production-minded GitOps setup for Kubernetes using **Argo CD + Kustomize**.

> Git is the single source of truth. Argo CD continuously reconciles the cluster to match this repo.

## Structure

```
gitops/
├── bootstrap/
│   └── root-app.yaml              # App-of-Apps entrypoint
├── argocd/
│   ├── project.yaml               # AppProject (scoped source + destinations)
│   ├── app-product-staging.yaml
│   └── app-product-production.yaml
└── apps/
    └── product/
        ├── base/                  # shared manifests
        │   ├── kustomization.yaml
        │   ├── serviceaccount.yaml
        │   ├── deployment.yaml
        │   ├── service.yaml
        │   ├── hpa.yaml
        │   ├── pdb.yaml
        │   └── networkpolicy.yaml
        └── overlays/
            ├── staging/
            │   ├── kustomization.yaml
            │   ├── namespace.yaml
            │   └── ingress.yaml
            └── production/
                ├── kustomization.yaml
                ├── namespace.yaml
                ├── ingress.yaml
                ├── patch-hpa.yaml
                └── patch-pdb.yaml
```

## Bootstrap (one time)

```bash
# 1. Argo CD installed in the cluster (namespace: argocd)
kubectl create namespace argocd
kubectl apply -n argocd -f https://raw.githubusercontent.com/argoproj/argo-cd/stable/manifests/install.yaml

# 2. Apply the App-of-Apps root — it creates the AppProject + Applications
kubectl apply -f gitops/bootstrap/root-app.yaml

# 3. Watch it converge
kubectl -n argocd get applications
```

After bootstrap, **Argo manages the rest from Git** — don't `kubectl apply` app manifests manually.

## Environments

| Env | Path | Namespace | Replicas | HPA |
|---|---|---|---|---|
| staging | `overlays/staging` | `product-staging` | 1 | 2–6 |
| production | `overlays/production` | `product-prod` | 3 | 3–10 |

## Promotion flow (the GitOps way)

1. CI builds the image and pushes an **immutable tag** (git SHA), e.g. `ghcr.io/example/product-api:sha-abc123`.
2. CI opens a PR that updates `images[].newTag` in `overlays/staging/kustomization.yaml`.
3. Merge → Argo auto-syncs **staging**.
4. After validation, a PR updates `overlays/production/kustomization.yaml` with the **same tag**.
5. Merge → Argo syncs **production**.

No `kubectl apply`, no cluster credentials in CI.

## Production guardrails already included

- **RollingUpdate** with `maxUnavailable: 0` (zero-downtime).
- **Readiness + liveness probes** on `/actuator/health`.
- **Resource requests/limits** + **HPA** on CPU.
- **PodDisruptionBudget** so voluntary disruptions keep capacity.
- **NetworkPolicy** (default-deny ingress except the ingress controller; DNS egress).
- **Hardened pod security**: non-root, read-only root fs, dropped capabilities, `seccompProfile: RuntimeDefault`.
- **Dedicated ServiceAccount** with `automountServiceAccountToken: false`.
- **Scoped AppProject** — only this repo and two namespaces.
- **Automated sync with prune + selfHeal** (remove or switch to manual sync for stricter prod control).

## Secrets

**Never commit plaintext secrets.** Use one of:
- **External Secrets Operator** (pull from AWS Secrets Manager / Vault)
- **Sealed Secrets** (encrypted `SealedSecret` in Git)
- **SOPS + age/KMS**

See `gitops/secrets/README.md`.

## Things to customise

- Image: replace `ghcr.io/example/product-api` with your real registry/image.
- Hostnames: `product.staging.example.com` / `product.example.com`.
- `ingress-nginx` namespace label in the NetworkPolicy (match your ingress controller).

## Validation

`.github/workflows/gitops-validate.yaml` runs on every PR:
- `kustomize build` both overlays
- `kubeconform -strict` schema validation
