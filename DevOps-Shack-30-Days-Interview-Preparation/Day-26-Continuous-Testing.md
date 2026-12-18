# Day 26: Continuous Testing

**Goal:** Place the right tests at the right pipeline stage (unit → integration → API/E2E → security/perf) with fast feedback.

## Learn (brief)

- **Continuous Testing** = automated tests execute in CI on every change, sized by risk. **Test pyramid:** many fast **unit tests** (bottom), fewer **integration/API tests**, few slow **E2E/UI tests** (top) — invert this and pipelines crawl.
- **Stage mapping:** commit → unit tests (seconds) → build/quality Sonar (Day 5) → integration against real deps (DB/testcontainers) → API/E2E smoke on staging → security scans (Day 6) → perf tests on schedule/release.
- **Fail fast:** cheap tests first; a 40-min E2E suite on every commit kills developer trust.
- **Test data/environment:** ephemeral envs per run (containers, test DBs), deterministic data, teardown — flaky tests are *bugs* (quarantine + fix or delete, never ignore).
- **Coverage gates:** measure coverage (JaCoCo) but gate on *new-code coverage* + critical paths, not vanity 100%.

## Hands-on task

```bash
# Maven project: unit tests already run in 'test' phase (Day 2)
mvn test
# coverage report:
mvn jacoco:report        # open target/site/jacoco/index.html

# Integration test against a real DB with Testcontainers (idea):
docker run -d --name testdb -e POSTGRES_PASSWORD=test -e POSTGRES_DB=testdb -p 5433:5432 postgres:16
# point your test jdbc url to localhost:5433 in the integration profile, run:
mvn -Pintegration verify

# API smoke test locally/against staging:
curl -sf http://localhost:8080/health && echo "SMOKE OK"
```

Wire it into Jenkins/Azure stage order: `unit tests → Sonar+coverage gate → integration → deploy staging → API smoke`. Time each stage once — interviewers ask "how long is your pipeline and what did you do about it?"

## Remember

```bash
mvn test                                   # unit (fast, in build)
mvn verify                                 # + integration/ITs (failsafe naming *IT)
mvn -Dtest=MyServiceTest test              # single class while debugging
# naming convention: *Test = unit (surefire), *IT = integration (failsafe)
```

## Top interview Q&A

**Q1. Test pyramid — why?**
Unit tests are cheapest/fastest/most precise; pushing everything to E2E makes suites slow/flaky/expensive. Pyramid balances speed, cost, confidence.

**Q2. Unit vs integration vs E2E difference?**
Unit = one component, mocks for deps. Integration = real components together (DB, APIs). E2E = whole system through UI/API as a user. Each catches different bug classes.

**Q3. Pipeline takes 45 min — optimisation plan?**
Profile stage times, parallelise tests/jobs, cache deps, run heavy suites nightly/not per-commit, split nightly full + per-commit smoke, bigger agents.

**Q4. Flaky test in CI — handling?**
Quarantine immediately (don't let it block forever or train people to ignore red), fix root cause (async/order/shared-state), delete if low value. Flakes are defects.

**Q5. Coverage gate settings in practice?**
Gate *new/changed code* coverage (e.g. ≥80%) + zero critical bugs (Sonar Day 5), not global 100% — global gates punish legacy code and encourage meaningless tests.

## Self-check

- [ ] Unit + coverage report generated locally
- [ ] Pipeline stages ordered cheap→expensive with a smoke test after deploy
- [ ] I can draw the test pyramid and place 3 test types on it
- [ ] I know *Test vs *IT naming and surefire/failsafe roles
