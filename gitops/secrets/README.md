# Secrets in GitOps

**Never commit plaintext secrets to this repo.**

Pick one approach and configure it before going live:

## Option A — External Secrets Operator (recommended on AWS)
```yaml
apiVersion: external-secrets.io/v1beta1
kind: ExternalSecret
metadata:
  name: product-db
spec:
  refreshInterval: 1h
  secretStoreRef:
    name: aws-secretsmanager
    kind: ClusterSecretStore
  target:
    name: product-db
  data:
    - secretKey: password
      remoteRef:
        key: prod/app/db
        property: password
```
Install ESO + a `ClusterSecretStore` bound to an IAM role (IRSA), then commit only the `ExternalSecret`.

## Option B — Sealed Secrets
```bash
kubeseal --format yaml < secret.yaml > sealed-secret.yaml
```
Commit the `SealedSecret`; only the cluster controller can decrypt it.

## Option C — SOPS + age/KMS
Encrypt values files / manifests with `sops` and commit the encrypted output.

## Rules
- No `Secret` manifests with `data:`/`stringData:` in Git.
- Reference secrets from workloads via env/volume, not inline.
- Rotate credentials in the source of truth (Secrets Manager/Vault), not in Git.
