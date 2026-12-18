# Day 28: DevOps Culture & Collaboration

**Goal:** Answer the people/process interview questions ("DevOps is not just tools") with credible, specific examples.

## Learn (brief)

- **Culture > tools:** shared responsibility ("you build it, you run it"), psychological safety to surface failures, blameless postmortems, continuous improvement (kaizen/retrospectives).
- **Dev vs Ops silos → **cross-functional teams** owning services end-to-end (SRE model: embedded reliability engineers set SLOs with product teams).
- **Collaboration mechanics:** trunk-based development + short-lived branches, PR culture, pair/mob work, communities of practice, internal developer platforms (IDP)/golden paths so teams self-serve within guardrails.
- **Metrics of culture (DORA):** deployment frequency, lead time for change, change failure rate, mean time to restore (MTTR) — measure outcomes, not busywork. Four sizing: elite/high/medium/low performers.
- **Blameless postmortem:** timeline, impact, root cause (5 Whys), action items with owners — fix the *system*, not blame the person.

## Hands-on task

Write a 1-page blameless postmortem template + fill one mock incident:

```
Title / Date / Severity / Owner (facilitator)
Impact: users affected, duration, error-budget burn
Timeline: detected (alert at T+3m) -> mitigated (rollback T+11m) -> resolved
Root cause (5 Whys chain ending in a process/tool gap, not a person)
Action items: [ ] owner + due date each (add alert on X, add test for Y, runbook Z)
Lessons shared: where posted, who was notified
```

Then map it: which Day-21 alert would have caught it earlier? Which Day-26 test would have prevented it? That linkage is exactly what senior interviewers listen for.

## Remember — phrases that land well

- "We track DORA metrics; our focus this quarter was change-failure rate."
- "Postmortems are blameless — action items target systems and runbooks."
- "Platform team provides paved roads (golden paths); product teams own their services."
- "On-call is shared with the service owners — feedback loop closes."

## Top interview Q&A

**Q1. "Is DevOps a team, a role, or a culture?"**
Primarily a **culture/practice** (shared ownership + automation + feedback). A platform/SRE team may *enable* it with paved roads, but product teams still own reliability of their services. Saying "we hired DevOps so devs don't care" exposes silo thinking.

**Q2. Worst production incident you handled? (STAR)**
Situation/Task (your role) → Action (detect via alert, rollback/mitigate) → Result (MTTR, users) → Prevention (test/alert/runbook added). Keep it blameless and systemic.

**Q3. How do you improve deployment frequency safely?**
Shorten batch size (smaller PRs, trunk-based), automate gates instead of meetings, feature flags to decouple deploy/release, measure DORA to prove progress.

**Q4. Devs resist automation/on-call duties — how handle?**
Start with pain they feel (slow envs, flaky deploys), provide paved paths + training pair sessions, make on-call fair/bounded with runbooks, celebrate quick wins publicly.

**Q5. What makes a good postmortem?**
Blameless, timeline-accurate, root cause beyond "human error", owned/dated action items, shared widely. The output is *system fixes*, not blame.

## Self-check

- [ ] I have a STAR incident story ready (with metrics)
- [ ] I can define the 4 DORA metrics cold
- [ ] I can explain "you build it, you run it" + paved roads in 30s
- [ ] I wrote a postmortem template with action items
