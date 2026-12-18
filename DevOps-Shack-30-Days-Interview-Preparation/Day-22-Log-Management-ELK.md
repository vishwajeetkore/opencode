# Day 22: Log Management (ELK Stack)

**Goal:** Ship app/VM logs into Elasticsearch, search them in Kibana, and explain structured logging + retention.

## Learn (brief)

- **ELK** = **E**lasticsearch (store/search logs) + **L**ogstash or **Beats** (collect/parse) + **Kibana** (visualise). Modern variant: Fluent Bit/Fluentd → Elasticsearch/OpenSearch → Kibana/OpenSearch Dashboards. Azure equivalent: Log Analytics + KQL.
- **Pipeline:** App → (stdout/journal) → shipper (Filebeat/Logstash) → index (timestamped indices, ILM retention) → query in Kibana (KQL/Lucene).
- **Structured logs (JSON)** beat free text: fields (`level`, `service`, `trace_id`, user) make filtering/aggregation possible. Log to **stdout** in containers — the platform collects it.
- Log levels discipline: ERROR (action), WARN, INFO, DEBUG (off/minimal in prod). **Never log secrets/PII.**
- Retention: hot/warm/cold tiers + ILM policies control cost; logs are expensive — retention is a budget decision interviewers probe.

## Hands-on task

Single-node lab with Docker Compose (Elastic + Kibana):

```bash
cat > docker-compose.yml <<'EOF'
services:
  es:
    image: docker.elastic.co/elasticsearch/elasticsearch:8.x.x
    environment: { discovery.type: single-node, xpack.security.enabled: "false" }
    ports: ["9200:9200"]
  kibana:
    image: docker.elastic.co/kibana/kibana:8.x.x
    environment: { ELASTICSEARCH_HOSTS: 'http://es:9200' }
    ports: ["5601:5601"]
    depends_on: [es]
EOF
docker compose up -d
# Generate logs from a containerised app shipping to stdout, e.g.:
docker run -d --log-driver=json-file --name demoapp busybox sh -c 'while true; do echo "{\"level\":\"INFO\",\"msg\":\"hello from app\"}"; sleep 2; done'
# Filebeat/Logstash config forwards /var/lib/docker/containers/...c-json.log (-lab sketch)
# Simpler lab path: index a sample with curl:
curl -X POST localhost:9200/logs-demo/_doc -H 'Content-Type: application/json' \
  -d '{"@timestamp":"2026-01-01T10:00:00Z","level":"ERROR","service":"checkout","msg":"payment failed"}'
```

In Kibana: **Discover** → create index pattern `logs-demo` → filter `level: ERROR` and `service: checkout`. That's the query loop interviewers describe as "find errors for service X in last hour".

## Remember

```bash
# JSON structured log line (what good looks like):
# {"ts":"2026-01-01T10:00:00Z","level":"ERROR","service":"checkout","trace_id":"abc123","msg":"payment failed: timeout"}
curl localhost:9200/logs-demo/_search?q=level:ERROR&pretty   # ad-hoc ES query
```

## Top interview Q&A

**Q1. Why centralise logs instead of SSH-ing to each VM?**
Searchable, correlated across instances/services, survives VM/container death, retention + access control. `grep` on 50 hosts doesn't scale or audit.

**Q2. Logstash vs Beats/Fluent Bit?**
Beats/Fluent Bit = lean collectors on the host (ship + light parse). Logstash = heavier JVM pipeline for complex parsing/enrichment. Many stacks: Fluent Bit → (Kafka) → Logstash/ES.

**Q3. Structured (JSON) vs plain text logs?**
JSON fields enable filtering/aggregation/dashboards and trace correlation. Text needs brittle regex parsing per format change.

**Q4. Retention/cost strategy?**
ILM: hot (7d, fast) → warm → cold/frozen → delete (e.g. 90d total). Sample/debug-heavy logs down; never retain raw secrets/PII.

**Q5. "Too many logs / ES red status" triage?**
Check disk watermark (95% read-only), shard count explosion from tiny indices, mapping explosion, ingestion spikes — shorten retention, rollover by size, cap fields.

## Self-check

- [ ] ES+Kibana up; I indexed a JSON log and queried it by field
- [ ] I can sketch shipper → index → Kibana + retention tiers
- [ ] I log structured JSON to stdout in my apps (habit)
- [ ] I can answer "find all errors for service X last hour" in words+query
