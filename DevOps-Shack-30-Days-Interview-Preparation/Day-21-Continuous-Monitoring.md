# Day 21: Continuous Monitoring

**Goal:** Explain metrics vs logs vs traces, and set up Prometheus + alerting (or Azure Monitor, Day 7) for a VM/container app.

## Learn (brief)

- **Monitoring** = continuously collecting signals to know *are we healthy?* Three pillars:
  - **Metrics** — numeric time-series (CPU %, request rate, error count) → dashboards + alerts.
  - **Logs** — timestamped events/text (Day 22). **Traces** — request path across services (OpenTelemetry).
- **Prometheus** (CNCF): pull-based scraping of `/metrics` endpoints, PromQL queries, time-series DB. **Alertmanager** routes alerts (email/Slack/PagerDuty) with grouping/inhibition.
- **Golden signals** (Google SRE): latency, traffic, errors, saturation — monitor these four first.
- **Azure equivalent:** Azure Monitor metrics + alerts (Lab 7/IaC Day 19 pattern — same concepts, managed).
- **SLI/SLO/SLA:** indicator you measure → objective you target (99.9%) → contract with customer. Alert on **SLO burn rate**, not raw CPU, in mature teams.
- **RED/USE methods** for services/hosts as interview-ready frameworks.

## Hands-on task

```bash
# Prometheus + node-exporter via Docker (quick lab):
docker network create mon
docker run -d --name node-exporter --network mon prom/node-exporter
cat > prometheus.yml <<'EOF'
global: { scrape_interval: 15s }
scrape_configs:
  - job_name: prometheus
    static_configs: [{ targets: ['localhost:9090'] }]
  - job_name: node
    static_configs: [{ targets: ['node-exporter:9100'] }]
EOF
docker run -d --name prometheus --network mon -p 9090:9090 \
  -v $PWD/prometheus.yml:/etc/prometheus/prometheus.yml prom/prometheus

# Explore: http://localhost:9090 -> Graph:  rate(process_cpu_seconds_total[1m])*100
# or node_cpu_seconds_total for host CPU; Status -> Targets shows 'up'
```

Add one alert rule file (`up == 0` for 1m → Alertmanager/email) and break the target (`docker stop node-exporter`) to watch it fire. In Azure, repeat the Day-7 pattern: Percentage CPU > 70% → action group.

## Remember

```promql
rate(http_requests_total[5m])                      # requests/sec (counter-aware)
histogram_quantile(0.95, rate(http_request_duration_seconds_bucket[5m]))   # p95 latency
up == 0                                            # target down alert
```

## Top interview Q&A

**Q1. Metrics vs logs vs traces — when which?**
Metrics = *how much/how bad* trends + alerting. Logs = *what happened exactly* (debugging). Traces = *where time went* across services. Complementary, not interchangeable.

**Q2. Pull (Prometheus) vs push (StatsD/agent)?**
Pull suits services exposing scrape endpoints, auto-discovery, knowing targets are *down* (`up`). Push suits short-lived/batch jobs that don't live to be scraped.

**Q3. Rate vs increase on counters?**
Counters only go up (total requests). `rate()` gives per-second average over window; use it for throughput/CPU — raw counter values are meaningless for alerting.

**Q4. Alert fatigue — how to avoid?**
Alert on user-facing SLO symptoms (error rate/latency burn), with thresholds + durations, grouping/inhibition in Alertmanager. Every alert must be actionable; tune or delete noisy ones.

**Q5. Prometheus vs Azure Monitor?**
Same concepts; Prometheus is self-hosted OSS (K8s-native), Azure Monitor is managed (platform metrics, Log Analytics KQL, built-in VM insights). Interviewers accept either if you show the *why* (signals → dashboards → alerts).

## Self-check

- [ ] Prometheus scraped a target to `up`, and I queried CPU/request rate
- [ ] An alert fired when I killed the target
- [ ] I can name golden signals + give an SLI example
- [ ] I can contrast metrics/logs/traces in one minute
