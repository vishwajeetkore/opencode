# Day 11: Azure DevOps Overview

**Goal:** Map Azure DevOps' five service areas and know when to pick Azure DevOps vs Jenkins/GitHub Actions.

## Learn (brief)

- **Azure DevOps** = Microsoft's ALM/DevOps platform (SaaS). Five pillars:
  1. **Azure Boards** — work tracking (sprints, backlogs, Kanban)
  2. **Azure Repos** — Git hosting (or TFVC legacy)
  3. **Azure Pipelines** — CI/CD (YAML or classic designer) — deep dive Day 12
  4. **Azure Artifacts** — private package feeds (Maven/npm/NuGet…) — Day 13
  5. **Azure Test Plans** — manual/exploratory testing management
- **Organisation → Project:** org contains projects; team project is the working container (repos, pipelines, boards inherit permissions).
- **Pipelines run on:** Microsoft-hosted agents (Linux/Windows/macOS pools; ubuntu-latest etc.) or self-hosted/Virtual Machine scale-set agents.
- **Environments** (dev/test/prod) with approvals/gates tie pipelines to deployment targets (AKS, App Service, VMs).

## Hands-on task

1. Sign in at <https://dev.azure.com>, create an organisation/project `devops-interview` (visibility: Private).
2. **Repos → Files**: create/import a Git repo; commit a file via web editor or `git push`.
3. **Boards**: create 2 work items (Task + Bug) on a sprint board — interviewers love "how do you track pipeline work?" with Boards answers.
4. Note where the 5 pillars live in the left nav; screenshot them for revision.

## Remember

```
Org → Project → { Boards | Repos | Pipelines | Artifacts | Test Plans }
Pipeline YAML lives in repo: azure-pipelines.yml (Day 12)
Agents: Microsoft-hosted (quick start) vs Self-hosted (private network/VPN needs)
```

## Top interview Q&A

**Q1. What is Azure DevOps and its key components?**
Microsoft's end-to-end DevOps platform: Boards (planning), Repos (Git), Pipelines (CI/CD), Artifacts (packages), Test Plans (testing) — integrated by identity/permissions per project.

**Q2. Azure DevOps vs Jenkins?**
Jenkins = self-hosted automation server, plugin-rich, you maintain infra. Azure DevOps = managed SaaS, integrated boards/repos/artifacts, YAML pipelines, strong Azure integration — less ops overhead.

**Q3. Microsoft-hosted vs self-hosted agents?**
Hosted: Microsoft VMs, ephemeral, no maintenance, no private-network access. Self-hosted: your machines, can reach on-prem/private VNets, you patch/maintain them.

**Q4. What is a Team Project?**
The container inheriting permissions/process templates (Agile/Scrum/CMMI): repos, boards, pipelines, and artifacts for one team/product live inside it.

**Q5. Where does IaC (Terraform) fit in Azure DevOps?**
Same Pipelines — a pipeline stage runs `terraform init/plan/apply` with state protected (Day 19), often using service connections for Azure auth.

## Self-check

- [ ] I can name all 5 Azure DevOps services and what each is for
- [ ] I created a project + repo and a board item
- [ ] I can compare hosted vs self-hosted agents in 2 lines
- [ ] I know org → project hierarchy
