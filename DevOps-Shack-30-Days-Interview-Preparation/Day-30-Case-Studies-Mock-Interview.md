# Day 30: Case Studies + Mock Interview (Final Day)

**Goal:** Convert 29 days of learning into interview performance: story-driven answers, a full-pipeline walkthrough, and a timed mock.

## Learn (brief) — case-study patterns interviewers love

- **"Deploy frequency went from monthly to daily"** — trunk-based + CI + feature flags; measurable via DORA lead time.
- **"Kubernetes migration"** — containers first (Day 8), GitOps/rolling updates (Day 10/27), observability before move (Day 21), rollback rehearsed.
- **"Incident → prevention loop"** — alert (Day 21) → rollback (Day 27) → postmortem actions: test (Day 26), gate (Day 5), runbook.
- **"Cost cut 40%"** — dealloc schedules, right-sizing, autoscaling, IaC policy tags (Days 15/20/29).
- **"Cloud migration"** — IaC landing zone (Day 18), pipeline parity dev→prod (Day 25 factor: parity), strangler-fig incremental moves.

Structure every story: **Problem (metric) → Constraint → Actions (tools by day/lifecycle) → Result (metric) → Lesson/next step.**

## Hands-on task: the 20-minute mock (record yourself)

**Part A — Pipeline walkthrough (5 min, uninterrupted):**
Walk the full chain aloud: Git commit → Maven build (Day 2) → Sonar gate (5) → OWASP/Trivy (6) → Nexus/ACR push (7/14) → deploy Tomcat/K8s/AKS (3/10/15) → monitoring/logs alerts (21/22). Name one failure mode + fix per stage.

**Part B — Rapid fire (pick 10, 60s each, out loud):**
1. CI vs CD delivery vs deployment?
2. Docker CMD vs ENTRYPOINT? Layer cache?
3. K8s Deployment/Service/probes?
4. Terraform state + remote backend locking?
5. Ansible idempotent — example?
6. Rolling vs blue-green vs canary + rollback?
7. Quality Gate vs Profile? Coverage traps?
8. Stop/deallocate vs reboot billing (Azure VM)?
9. Golden signals + a good alert you designed?
10. A production incident STAR story?
11. Secrets in pipelines — the correct pattern?
12. Scaling DevOps for 50 teams — first 3 moves?

**Part C — Weak-spot loop:** note every hesitation. Re-open that Day file, redo its hands-on mini-task, re-answer. Repeat until clean.

## Remember — opening 90 seconds of *any* DevOps interview

> "I build automated delivery pipelines — commit to production — with quality/security gates, infrastructure as code, and observable releases. This month I delivered [your best hands-on: e.g. 'a Maven→Sonar→Nexus→Docker→AKS pipeline with Terraform-provisioned infra and Prometheus alerting']. I measure success with DORA metrics and SLO burn alerts, and I debrief incidents blamelessly into pipeline improvements."

Adapt bracketed part to *your* strongest hands-on day.

## Final self-check (all 30 days)

- [ ] Linux trio + grep/find/tail by muscle memory · Git branching/merge-rebase · ✅ Day 1–2 foundations
- [ ] Maven lifecycle, Tomcat deploy, Jenkinsfile, Sonar gate · ✅ Days 2–5
- [ ] OWASP/Trivy, Nexus snapshots, Dockerfile+Compose, YAML, K8s rollout/rollback · ✅ Days 6–10
- [ ] Azure DevOps pillars, YAML pipeline + approvals, Artifacts feed, ACR+AcrPull, AKS deploy · ✅ Days 11–15
- [ ] Ansible idempotent playbook, Terraform lifecycle+modules, Azure backend, pipeline-applied IaC, best-practice checklist · ✅ Days 16–20
- [ ] Prometheus/Azure Monitor alerts, ELK structured logs, orchestrator comparison, serverless trade-offs, 12-factor audit · ✅ Days 21–25
- [ ] Test pyramid placement, deployment strategies + DB expand-contract, DORA/postmortem story, platform/golden-path scaling · ✅ Days 26–29
- [ ] Mock recorded, weak spots re-drilled, 90-second intro fluent · ✅ Today

**Day 30 PASS = you can narrate the full pipeline + one incident story + scaling story without reading.** Book the interview. 🚀
