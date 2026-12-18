# DevOps Shack — 30 Days Interview Preparation

A **30-day, one-topic-per-day** DevOps interview preparation plan, aligned with the
[DevOps Shack](https://www.youtube.com/@devopsshack) *"30 Days of DevOps"* syllabus
(upstream notes: <https://github.com/jaiswaladi246/30-Days-Of-DevOps>).

Each day file has the same simple structure:

1. **Goal** — what you will be able to explain/do
2. **Learn** — core concepts in brief
3. **Hands-on task** — something practical to run/build
4. **Remember** — key commands / config snippet
5. **Top interview Q&A** — likely questions with short, speakable answers
6. **Self-check** — tick-box revision checklist

> **How to use:** 1 day = ~1–2 hours. Learn → do the hands-on → say the Q&A answers **out loud** (interviews are spoken, not typed). Revisit the Self-check next morning before the next day.

## Schedule

| Day | Topic | File |
|---|---|---|
| 1 | DevOps Introduction & Culture | [Day-01](Day-01-DevOps-Introduction.md) |
| 2 | Maven | [Day-02](Day-02-Maven.md) |
| 3 | Apache Tomcat | [Day-03](Day-03-Tomcat.md) |
| 4 | Jenkins | [Day-04](Day-04-Jenkins.md) |
| 5 | SonarQube | [Day-05](Day-05-SonarQube.md) |
| 6 | OWASP Dependency-Check & Trivy | [Day-06](Day-06-OWASP-Trivy-Security.md) |
| 7 | Artifacts & Nexus Repository | [Day-07](Day-07-Nexus-Artifacts.md) |
| 8 | Docker | [Day-08](Day-08-Docker.md) |
| 9 | YAML | [Day-09](Day-09-YAML.md) |
| 10 | Kubernetes | [Day-10](Day-10-Kubernetes.md) |
| 11 | Azure DevOps Overview | [Day-11](Day-11-Azure-DevOps.md) |
| 12 | Azure Pipelines | [Day-12](Day-12-Azure-Pipelines.md) |
| 13 | Azure Artifacts | [Day-13](Day-13-Azure-Artifacts.md) |
| 14 | Azure Container Registry (ACR) | [Day-14](Day-14-ACR.md) |
| 15 | Azure Kubernetes Service (AKS) | [Day-15](Day-15-AKS.md) |
| 16 | Ansible | [Day-16](Day-16-Ansible.md) |
| 17 | Terraform | [Day-17](Day-17-Terraform.md) |
| 18 | Terraform with Azure | [Day-18](Day-18-Terraform-Azure.md) |
| 19 | Azure DevOps + Terraform | [Day-19](Day-19-AzureDevOps-Terraform.md) |
| 20 | IaC Best Practices | [Day-20](Day-20-IaC-Best-Practices.md) |
| 21 | Continuous Monitoring | [Day-21](Day-21-Continuous-Monitoring.md) |
| 22 | Log Management (ELK) | [Day-22](Day-22-Log-Management-ELK.md) |
| 23 | Infrastructure Orchestration | [Day-23](Day-23-Orchestration.md) |
| 24 | Serverless (Azure Functions) | [Day-24](Day-24-Serverless-Functions.md) |
| 25 | Cloud-Native Architecture | [Day-25](Day-25-Cloud-Native.md) |
| 26 | Continuous Testing | [Day-26](Day-26-Continuous-Testing.md) |
| 27 | Release Management & Deployment Strategies | [Day-27](Day-27-Release-Management.md) |
| 28 | DevOps Culture & Collaboration | [Day-28](Day-28-DevOps-Culture.md) |
| 29 | Scaling DevOps | [Day-29](Day-29-Scaling-DevOps.md) |
| 30 | Case Studies + Mock Interview | [Day-30](Day-30-Case-Studies-Mock-Interview.md) |

## Foundation revision (read alongside Days 1–5, interviewers ask these first)

- [Linux Interview Quick Revision](Foundation-Linux-Interview-Revision.md) — commands, permissions, networking, processes
- [Git Interview Quick Revision](Foundation-Git-Interview-Revision.md) — branching, merge vs rebase, stash, conflicts

## The full pipeline in one picture (what interviewers want you to be able to explain)

```
Code (Git) → Build (Maven) → Test + Quality (SonarQube, OWASP/Trivy)
  → Artifact (Nexus / Azure Artifacts / ACR for images)
  → Deploy on Tomcat / Docker / Kubernetes / AKS
  → Infra by Code (Terraform/Ansible) → Release (Jenkins / Azure Pipelines)
  → Observe (Monitoring + Logs + Alerts)
```

If you can walk through this chain with one real example from your hands-on days, you cover ~80% of DevOps interviews.

## Rules for these 30 days

1. **One day, one topic** — finish the hands-on before moving on.
2. **Type every command yourself** at least once; don't only read.
3. **Unexplained = not learned.** If you can't answer a Q&A out loud, re-read that section.
4. **Revision loop:** skim yesterday's Self-check every morning (5 min).
5. **Day 30 is a mock interview** — speak answers, take notes on weak spots, and revisit those days.

*Syllabus alignment: DevOps Shack "30 Days of DevOps". These are original study notes written for revision — watch the videos for the full demos.*
