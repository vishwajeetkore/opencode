# Day 12: Azure Pipelines (CI/CD)

**Goal:** Write an `azure-pipelines.yml` that builds with Maven, runs Sonar/Trivy gates, publishes an artifact/image, and deploys with an approval environment.

## Learn (brief)

- YAML pipeline structure: `trigger` → `pool` (agent) → `variables` → `stages` → `jobs` → `steps` (`script`/`task`).
- **Classic vs YAML pipelines:** YAML = code-reviewed, versioned with repo (preferred). Classic = designer GUI, harder to audit/reuse.
- **Templates & reuse:** shared steps via `template:` files; parameters for env (dev/prod).
- **Service connections:** pre-authenticated links (Azure subscription, Docker registry, Kubernetes) — pipelines reference them; secrets stay in Azure DevOps/Azure Key Vault, never in YAML.
- **Environments + approvals:** deployment jobs target an Environment; checks (approver, branch policies) gate prod.
- **Artifacts between stages:** `publish`/`download` artifact or push to ACR (Day 14) — each stage may run on a fresh agent, so pass files explicitly.

## Hands-on task

Create `azure-pipelines.yml` in your Day-11 repo (Java/Maven sample):

```yaml
trigger:
  branches: { include: [main] }
pool:
  vmImage: ubuntu-latest
variables:
  imageName: myapp
stages:
- stage: Build
  jobs:
  - job: BuildJob
    steps:
    - task: Maven@4
      inputs: { mavenPomFile: 'pom.xml', goals: 'clean package -DskipTests' }
    - task: PublishPipelineArtifact@1
      inputs: { targetPath: '$(Build.SourcesDirectory)/target/*.war', artifact: 'war' }
      displayName: 'Publish WAR'
- stage: DeployDev
  dependsOn: Build
  jobs:
  - deployment: Deploy
    environment: 'dev'
    strategy:
      runOnce:
        deploy:
          steps:
          - download: none
          - task: CopyFilesOverSSH@0   # or AzureWebApp/Kubernetes tasks per target
            inputs: { sshEndpoint: 'vm-ssh', sourceFolder: '$(Pipeline.Workspace)/war', targetFolder: '/opt/tomcat/webapps' }
```

Run it (Pipelines → New → connect repo → select this YAML). Fix YAML errors from the run log — that's the real learning loop. Add an **approval** on a `prod` environment (Environments → approvals/checks → add approver) to see gated deployments.

## Remember

```yaml
trigger: [main]                      # run on push to main
pool: { vmImage: 'ubuntu-latest' }   # Microsoft-hosted agent
steps:
- script: echo "Hello"               # inline shell
- task: Maven@4                      # marketplace task (versioned)
# secrets: $(variable) from UI/KeyVault, service connections for clouds/registries
```

## Top interview Q&A

**Q1. YAML vs classic pipeline?**
YAML lives in Git: reviewed, versioned, reusable via templates, works across repos. Classic is GUI-driven, stored only in Azure DevOps, harder to audit — prefer YAML.

**Q2. How do stages share files if agents are ephemeral?**
Explicitly: PublishPipelineArtifact/download, push image to ACR, or commit to Artifacts feed. Don't assume filesystem carries over between jobs/agents.

**Q3. What is a service connection?**
A named, authorised link from Azure DevOps to an external system (Azure subscription, registry, K8s). Pipelines use it without embedding credentials in code.

**Q4. How do you gate production deployments?**
Environment with approval checks (approvers, required branches), plus branch policies on protected branches (PR reviews + build validation).

**Q5. Pipeline runs on every PR but slow (20 min) — optimisations?**
Cache dependencies (Maven/NuGet via `Cache@2`), parallelise jobs, run tests in parallel, use larger/self-hosted agents, split stages so only affected paths build (path filters in trigger).

## Self-check

- [ ] A YAML pipeline ran green from my repo
- [ ] I published/downloaded an artifact between stages (or pushed an image)
- [ ] I created a service connection (any type) without hardcoding secrets
- [ ] I added an environment approval gate and triggered it
