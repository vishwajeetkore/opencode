# Day 27: Release Management & Deployment Strategies

**Goal:** Explain release versioning and deployment strategies (rolling, blue-green, canary) with rollback — the "how do you deploy safely?" interview core.

## Learn (brief)

- **Release management** = planning, versioning, approving, and tracking what ships: **SemVer** (`MAJOR.MINOR.PATCH` — breaking/feature/fix), release branches, changelogs, sign-offs. Git Flow/trunk-based are the two common branching models.
- **Deployment strategies:**
  - **Rolling** — replace instances gradually (K8s default). Simple, tiny capacity dip during rollout.
  - **Blue-Green** — two full environments; switch traffic atomically; rollback = switch back. Needs double capacity, clean cutover.
  - **Canary** — small % traffic to new version, watch metrics, ramp 1% → 100%. Safest for risky changes.
  - **Recreate** — kill all, start new (downtime; labs only).
- **Feature flags** decouple deploy from release (ship dark, enable per user/%) — enables canary/kill-switch without redeploy.
- **Rollback plan is part of the release:** previous artifact/image retained, DB migrations backward-compatible (expand-contract) so old code runs on new schema during rollback window.

## Hands-on task

On Kubernetes (Day 10/15 cluster):

```bash
# Rolling update in slow motion:
kubectl rollout status deployment/myapp
kubectl set image deployment/myapp myapp=myapp:v2
kubectl rollout status deployment/myapp     # watch surge/unavailable behaviour
kubectl rollout history deployment/myapp
kubectl rollout undo deployment/myapp       # rollback = previous ReplicaSet

# Blue-green sketch (two Deployments + one Service selector switch):
kubectl apply -f blue.yaml   # myapp-blue  (v1)
kubectl apply -f green.yaml  # myapp-green (v2)
kubectl patch svc myapp -p '{"spec":{"selector":{"version":"green"}}}'   # atomic switch
# rollback: patch selector back to blue
```

With pipelines: tag images `v1.2.3` + git SHA (Day 14), keep previous tag deployable, gate prod by approval (Day 12), post-deploy smoke (Day 26).

## Remember

```bash
# SemVer increments:
# MAJOR breaking (v2.0.0) · MINOR backward-compatible feature (v1.3.0) · PATCH fix (v1.2.1)
kubectl rollout history deployment/<name>   # revision table = your rollback menu
```

## Top interview Q&A

**Q1. Rolling vs blue-green vs canary?**
Rolling = gradual instance replacement (default, simple). Blue-green = parallel envs + instant switch/rollback (needs 2× capacity). Canary = percentage ramp with metric watch (safest, needs traffic splitting + observability).

**Q2. How is rollback planned *before* release?**
Previous artifact retained + immutable tags, backward-compatible DB migrations, feature-flag kill switch, rehearsed `rollout undo`/traffic switch, defined rollback trigger (error budget/metric threshold).

**Q3. SemVer rules?**
MAJOR=incompatible API change, MINOR=backward-compatible feature, PATCH=backward-compatible fix. Tag releases; never overwrite a published version.

**Q4. DB migration broke rollback — how prevent?**
Expand-contract: add new columns (expand) → deploy code using both → migrate data → drop old (contract) in a *later* release. Old code must run during the window.

**Q5. Feature flags vs canary?**
Canary limits *infrastructure* exposure (% instances/traffic). Flags control *behaviour* per user/context without redeploy — often combined (flag-on for canary cohort).

## Self-check

- [ ] I ran a rolling update + `rollout undo` on K8s
- [ ] I can sketch blue-green switch + rollback in 4 commands
- [ ] I can explain expand-contract DB migration
- [ ] I tag releases SemVer + SHA and keep previous deployable
