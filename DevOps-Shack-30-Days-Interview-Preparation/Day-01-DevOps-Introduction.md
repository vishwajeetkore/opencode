# Day 1: DevOps Introduction & Culture

**Goal:** Explain DevOps, its lifecycle, and why companies adopt it — the first 2 minutes of almost every DevOps interview.

## Learn (brief)

- **What is DevOps?** A culture + practices that merge development (write code) and operations (run code) so software is released **faster, safer, and repeatedly**. Not a tool — tools support it.
- **Problem it solved:** Dev wrote code, Ops blamed deployment, releases were monthly and risky ("works on my machine"). DevOps = shared responsibility, automation, fast feedback.
- **DevOps lifecycle (∞ loop):** Plan → Code → Build → Test → Release → Deploy → Operate → Monitor → back to Plan.
- **Core practices:** CI (Continuous Integration), CD (Continuous Delivery/Deployment), IaC (Infrastructure as Code), automation, monitoring, collaboration.
- **Benefits:** faster releases, fewer defects (automated tests), quicker rollback, better reliability, happier teams.
- **Roles:** DevOps Engineer = glue between Dev, QA, Ops, Security (DevSecOps), SRE. You automate pipelines, infra, monitoring.
- **Interview framing:** always connect a tool to the lifecycle stage it serves (e.g. "Jenkins = CI, Terraform = IaC, Prometheus = monitoring").

## Hands-on task

1. Pick any app you know (your own project, GitHub sample).
2. Write its lifecycle on paper: how code would go from laptop to production using only tools from this 30-day plan.
3. Practise this 60-second answer out loud: *"What is DevOps and why is it important?"*

## Remember — the one-liner

> "DevOps is a culture and set of automated practices that shortens the development lifecycle and delivers software continuously with high quality."

## Top interview Q&A

**Q1. What is DevOps?**
A culture and engineering practice unifying development and operations through automation and collaboration, so teams can build, test, and release software faster and more reliably.

**Q2. Difference between Agile and DevOps?**
Agile = how you *plan and build* work (sprints, iterations). DevOps = how you *deliver and run* it (CI/CD, automation, monitoring). They complement each other.

**Q3. CI vs CD?**
CI = automatically build + test every commit into an artifact. CD (Delivery) = artifact always ready to deploy, manual approval to prod. CD (Deployment) = auto-deploy to prod after tests pass.

**Q4. Why does DevOps need automation?**
Manual steps are slow, error-prone, and don't scale. Automation makes pipelines repeatable, auditable, and fast.

**Q5. Most important DevOps skill employers test first?**
Hands-on pipeline thinking: Git → build → test → artifact → deploy → monitor, plus Linux fundamentals (`Foundation-Linux-Interview-Revision.md`).

## Self-check

- [ ] I can explain DevOps in 60 seconds without reading
- [ ] I can name all 8 lifecycle stages and a tool for each
- [ ] I can explain CI vs CD (delivery vs deployment)
- [ ] I know DevOps ≠ only tools / ≠ only cloud
