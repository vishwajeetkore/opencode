# Day 25: Cloud-Native Architecture

**Goal:** Explain the 12-factor app + microservices patterns and map them to everything built in Days 1–24.

## Learn (brief)

- **Cloud-native** = building apps *for* cloud properties: elastic, resilient, observable, disposable — not lift-and-shift VMs.
- **Twelve-Factor App** (the checklist interviewers quote): codebase/Git (1 version many deploys), **dependencies** explicit (Maven/Docker), **config in env** never code, **backing services** as attached resources (DB via URL), **stateless processes** (state in DB/cache), **port binding** self-contained, **concurrency** via processes (scale out), **disposability** (fast start, graceful shutdown), dev/prod parity (Docker/K8s everywhere), **logs as event streams** (stdout), admin processes as one-offs (`kubectl exec`/jobs).
- **Microservices:** small services per business capability, independently deployable/scalable, API-first, faults isolated. **Costs:** network complexity, distributed tracing (Day 21), data consistency, operational overhead — monolith-modular is often the right start.
- **Patterns:** API Gateway, service discovery, circuit breaker/retry with backoff, bulkhead, CQRS/event-driven (Day 24), secrets/config management, GitOps delivery (Argo CD — progressive delivery).
- **Resilience:** health/readiness probes, autoscaling (HPA), timeouts/retries, circuit breakers, graceful degradation, chaos testing.

## Hands-on task

Audit one of your labs against the 12 factors (pick the Day-10/15 app):

```
1. Config in env?        -> move DB password/URL to env/Secret, prove by changing env only
2. Stateless?            -> run 2 replicas behind Service; kill one pod; traffic still served
3. Logs to stdout?       -> kubectl logs works, no file-based log reliance
4. Disposability?        -> SIGTERM handling; pod terminates cleanly on rollout (check logs)
5. Backing services?     -> DB connection via env var, swap local->AKS DB without code change
```
Write the completed audit as a table — it's a portfolio artefact for interviews.

## Remember

```bash
# Env-config proof:
kubectl set env deployment/myapp DB_HOST=db.example.com
kubectl rollout status deployment/myapp     # pods recreated with new config, no rebuild

# Readiness vs liveness (know this cold):
# livenessProbe  -> restart container if hung
# readinessProbe -> remove from Service endpoints if not ready to receive traffic
```

## Top interview Q&A

**Q1. What is cloud-native?**
Designing for elastic, resilient, observable cloud operation: containers, declarative orchestration, immutable infra, microservices/APIs, automation — Day 25 is the synthesis of Days 8–24.

**Q2. Twelve-factor: pick 4 and why they matter in prod?**
Config-in-env (different envs same image), stateless processes (scale + kill freely), disposability (fast resilient deploys), logs-as-streams (centralised observability). Any 4 earns the point.

**Q3. Microservices vs monolith?**
Microservices: independent deploy/scale/fault isolation per domain, at cost of distributed complexity. Modular monolith often simpler early; split when team/deploy bottlenecks hurt. Interviewers reward nuance, not dogma.

**Q4. Liveness vs readiness probe difference?**
Liveness failure → container restarted (hung process). Readiness failure → pod removed from Service (not ready for traffic, still running). Wrong probe = outages or restart loops.

**Q5. Graceful shutdown/disposability in K8s?**
On termination: endpoint removed, SIGTERM delivered; app should finish in-flight requests within `terminationGracePeriodSeconds` then exit. Long hooks block rollouts.

## Self-check

- [ ] I audited a prior lab against 12-factor and fixed config/statelessness
- [ ] I can explain microservices trade-offs without hype
- [ ] Probes explained + applied to a Deployment
- [ ] I can tie Days 1–24 tools to cloud-native principles in one diagram
