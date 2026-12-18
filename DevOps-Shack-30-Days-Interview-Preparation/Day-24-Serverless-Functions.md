# Day 24: Serverless Computing (Azure Functions)

**Goal:** Explain serverless trade-offs and deploy a tiny HTTP-triggered Azure Function, invoked from a pipeline.

## Learn (brief)

- **Serverless** = you upload code (a *function*); the cloud runs it **on event**, scales per-request, and bills per execution (consumption). No VM to patch/scale — but cold starts, timeouts, and vendor event-model lock-in apply.
- **Azure Functions** triggers: HTTP, Timer (cron), Queue, Blob, Event Grid... **Bindings** (input/output) connect to Storage/DBs without SDK boilerplate.
- **Plans:** Consumption (pay-per-use, cold starts) vs Premium (warm instances, VNET) vs Dedicated (always-on). Pick by latency/cost profile.
- **Event-driven architecture:** Event Grid/queue → function → downstream. Idempotency + retries + poison-message handling are *your* job serverlessly.
- **When NOT serverless:** long-running (>~10 min limits on consumption), steady high-throughput baseline (dedicated cheaper), heavy local state/GPU, strict latency.

## Hands-on task

```bash
# Prerequisites: Azure Functions Core Tools + .NET or Python runtime
func init serverless-lab --python
cd serverless-lab
func new --template HttpTrigger --name HelloFunc
# edit HelloFunc/function.json + __init__.py: return "Hello, <name>!" from query param

# Deploy (creates storage + function app if needed):
func azure functionapp publish <your-function-app-name>
# Test:
curl "https://<your-function-app-name>.azurewebsites.net/api/HelloFunc?name=DevOps"
# List/wire into pipeline: azure/functions-action@... with publish profile / OIDC (Day 19 pattern)
```

Timer variant for interview demo: `func new --template TimerTrigger` with NCRONTAB cron `0 */5 * * * *` (runs every 5 min) — watch it in the portal's left-menu *Functions → Monitor*.

## Remember

```bash
func start                                   # local host (Azurite for storage emul.)
func azure functionapp publish <app>         # deploy
# HTTP endpoint pattern: https://<app>.azurewebsites.net/api/<FunctionName>?code=<key>
# Function keys (host/function keys) protect HTTP endpoints — use them / APIM in front
```

## Top interview Q&A

**Q1. Serverless vs containers/VMs — when each?**
Serverless: spiky/event-driven, short tasks, cost-sensitive idle. Containers/K8s: long-running services, steady load, custom runtimes/networking. VMs: legacy/full-control cases.

**Q2. Cold start problem + mitigations?**
First invocation provisions runtime (lazy platform) = latency. Mitigate: Premium plan with pre-warmed instances, keep-alive pings (hacky), smaller dependencies/languages.

**Q3. Billing model?**
Consumption plan: per-execution + per-GB-second execution time. Idle = ₹0 — ideal for bursty workloads; predictable baselines can cost more than reserved containers.

**Q4. Reliability patterns you must design?**
Idempotent handlers (queues deliver at-least-once), retries/DLQ for poison messages, timeouts kept < plan limit, structured logs (Day 22) because instances are ephemeral.

**Q5. Security for HTTP functions?**
Function/host keys or Entra ID auth / API Management front door; Managed Identity for downstream Azure resources (no connection-string secrets in code).

## Self-check

- [ ] A deployed function responded to curl with my name parameter
- [ ] I can explain triggers/bindings + 3 plans
- [ ] I can argue serverless vs container for two example workloads
- [ ] I know cold-start + idempotency responsibilities
