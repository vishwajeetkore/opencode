# Day 29: Scaling DevOps

**Goal:** Explain how pipelines, platforms, and teams scale from 1 app/5 devs to 200 services without chaos or ticket queues.

## Learn (brief)

- **Scaling pains:** pipeline queues, snowflake servers, YAML copy-paste × 50 repos, secret sprawl, snowballing cloud costs, per-team reinvention.
- **Platform engineering / IDP (Internal Developer Platform):** paved roads — golden-path templates (GitHub/Azure repo templates), shared pipeline libraries, self-service environments, pre-wired observability/security. Teams consume, platform team maintains.
- **Pipeline scaling techniques:** reusable templates/step libraries, matrix builds, caching (Day 12), remote/build-cache, ephemeral preview envs per PR, self-hosted runner pools with autoscaling, stage-level parallelism.
- **Multi-team patterns:** platform team + stream-aligned teams (Team Topologies), paved-road adoption metrics, RFC/ADR decisions for standards.
- **Cost scaling:** tagging + budgets/alerts (Day 20), right-sizing, autoscaling policies (HPA/cluster-autoscaler Day 15), FinOps reviews in pipelines (policy-as-code: deny untagged/oversized resources).

## Hands-on task

Refactor one pipeline into reusable form:

```yaml
# templates/build.yml  (shared; versioned in a platform repo)
parameters: [mavenGoals]
steps:
- task: Maven@4
  inputs: { goals: '${{ parameters.mavenGoals }}' }
- task: Cache@2
  inputs: { key: 'maven | "$(Agent.OS)" | **/pom.xml', restoreKeys: ['maven | "$(Agent.OS)"'], path: '$(Pipeline.Workspace)/.m2' }
```
```yaml
# azure-pipelines.yml (consumer repo — 5 lines, inherits the standard)
extends:
  template: templates/build.yml@platform
  parameters: { mavenGoals: 'clean package' }
resources:
  repositories:
  - repository: platform
    type: git
    name: platform-templates
    ref: v1.2.0            # PINNED version — upgrades are deliberate PRs
```

Then sketch your scaling one-pager: current bottleneck → template/platform fix → metric that proves it (pipeline duration p95, % teams on golden path).

## Remember

```
Golden path > mandate.  Version templates like products.  Measure adoption + lead time.
Policy-as-code (OPA/Checkov/Azure Policy) scales guardrails better than wiki pages.
```

## Top interview Q&A

**Q1. Your pipeline serves 60 teams — first scaling moves?**
Shared templates (pinned versions), dependency caching, parallel jobs, ephemeral per-PR envs, self-hosted runner autoscaling pools, pipeline-as-product ownership with SLAs.

**Q2. Platform team vs do-nothing/tools-for-all?**
Platform team builds paved roads (IDP templates, shared pipelines, observability defaults) that stream teams self-serve from — avoiding both ticket-queue bottlenecks and every-team-reinvents chaos.

**Q3. How do you standardise without slowing teams?**
Golden paths are opt-in defaults with escape hatches; standards enforced by policy-as-code checks (lint/scan/tagging) in pipelines, not manual approvals.

**Q4. Secrets at scale?**
Central vault (Key Vault), workload/managed identities, OIDC federation (Day 19), short-lived tokens, rotation policy — one pattern org-wide, zero secrets in repos.

**Q5. Measure DevOps scaling success how?**
DORA (Day 28) per team, pipeline p95 duration, golden-path adoption %, infra cost per deploy, incident MTTR trend. If lead time doesn't drop, the platform is theatre.

## Self-check

- [ ] I extracted a shared pipeline template and pinned its version in a consumer
- [ ] I can describe a paved-road/IDP in 30 seconds with an example
- [ ] I can list 4 scaling bottlenecks + the fix/metric for each
- [ ] Policy-as-code replaces wiki rules in my story
