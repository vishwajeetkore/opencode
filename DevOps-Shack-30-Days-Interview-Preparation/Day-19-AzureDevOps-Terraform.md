# Day 19: Azure DevOps + Terraform (Pipeline-Driven IaC)

**Goal:** Run `plan` on PRs and `apply` from a gated pipeline stage using a service connection — no laptop applies to prod.

## Learn (brief)

- Terraform in CI: **plan artifact** reviewed on every PR → merge → **apply stage** (with environment approval for prod) applies *exactly that saved plan* (`apply tfplan`) — what was reviewed is what runs.
- **Auth options:** (best) **OIDC/federated credential** — pipeline exchanges Azure DevOps OIDC token for Entra ID token, no stored secret; or service principal secret in a service connection (rotate it!). Laptop `az login` never belongs in prod pipelines.
- **State in pipeline:** backend config (Day 18) lives in code; pipeline runs `init` with backend + env-specific `-backend-config`/`key` per environment. Locking prevents concurrent applies; add concurrency limits on stages.
- **Pipeline pattern:** 1 job validate+fmt → job plan (publish plan artifact + PR comment) → approval → apply job. Cache providers (`~/.terraform.d/plugin-cache`) to speed init.

## Hands-on task

`azure-pipelines.yml` (Terraform installed on hosted agent):

```yaml
trigger: [main]
pool: { vmImage: ubuntu-latest }
variables: { TF_IN_AUTOMATION: 'true' }
stages:
- stage: Plan
  jobs:
  - job: PlanJob
    steps:
    - task: TerraformInstaller@1
      inputs: { terraformVersion: 'latest' }
    # service connection created in UI (Azure subscription, workload identity preferred)
    - task: Terraform@1
      displayName: 'init (remote backend)'
      inputs:
        provider: 'azurerm'
        command: 'init'
        workingDirectory: '$(Build.SourcesDirectory)/tfapp'
        backendAzureRmResourceGroupName: 'tfstate-rg'
        backendAzureRmStorageAccountName: '<STATE_STORAGE>'
        backendAzureRmContainerName: 'tfstate'
        backendAzureRmKey: 'dev.terraform.tfstate'
    - task: Terraform@1
      displayName: 'plan -out'
      inputs:
        provider: 'azurerm'
        command: 'plan'
        workingDirectory: '$(Build.SourcesDirectory)/tfapp'
        environmentServiceNameAzureRM: '<SERVICE_CONNECTION_NAME>'
        commandOptions: '-out=$(Build.SourcesDirectory)/tfplan'
    - publish: $(Build.SourcesDirectory)/tfplan
      artifact: tfplan
- stage: ApplyProd
  dependsOn: Plan
  jobs:
  - deployment: Apply
    environment: 'prod'                 # approvals configured on this environment
    strategy:
      runOnce:
        deploy:
          steps:
          - download: none
          - task: Terraform@1
            inputs:
              provider: 'azurerm'
              command: 'apply'
              workingDirectory: '$(Build.SourcesDirectory)/tfapp'
              environmentServiceNameAzureRM: '<SERVICE_CONNECTION_NAME>'
              commandOptions: '$(Pipeline.Workspace)/tfplan/tfplan'
```

Setup: **Project settings → Service connections → New → Azure Resource Manager** (Workload identity federation if your org enables it), grant the pipeline identity permissions on target scopes (Owner/Contributor on RG + Reader where needed — least privilege!). Add **prod environment approval**.

## Remember

```bash
# The golden rule: reviewed plan == applied plan
terraform plan -out=tfplan && terraform apply tfplan      # never bare apply in CI
# Concurrency: one apply per env at a time (state lock + stage concurrency settings)
```

## Top interview Q&A

**Q1. Why run Terraform from a pipeline instead of laptops?**
Consistency, audit trail, approvals, locked concurrent applies, saved-plan integrity. Laptop applies drift and can't be reviewed.

**Q2. Plan in PR stage, apply after merge — why save the plan artifact?**
Guarantees the infrastructure applied is byte-identical to what reviewers approved; re-planning at apply time could pick up drift/changes in between.

**Q3. How does the pipeline authenticate to Azure?**
Service connection: preferably OIDC workforce federation (short-lived token, no secret to rotate); fallback service principal secret stored in Azure DevOps secrets, rotated regularly.

**Q4. Two pipelines apply same env simultaneously?**
State lease lock serialises Terraform; additionally set stage concurrency/queue policies so applies queue.

**Q5. Pipeline `apply` failed halfway — state of infra?**
Terraform state reflects what succeeded before failure (resources created are recorded). Fix code/creds, re-run plan (shows remaining diff) → apply converges. Never hand-delete state entries to "fix" it.

## Self-check

- [ ] PR/pipeline run produced a saved plan artifact
- [ ] Apply ran only after environment approval (prod gate)
- [ ] Auth used a service connection (no secrets in YAML/repo)
- [ ] I can explain saved-plan + locking in one breath
