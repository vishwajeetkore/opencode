# Day 9: YAML

**Goal:** Read and write correct YAML for Docker Compose, Kubernetes, Ansible, and CI pipelines — without indentation errors.

## Learn (brief)

- **YAML** ("YAML Ain't Markup Language") is the human-readable config format behind Compose, Kubernetes manifests, Ansible playbooks, GitHub/Azure Pipelines, and Jenkins-on-Kubernetes.
- **Golden rules:**
  1. **Indentation = structure** (2 spaces typical). Tabs are **illegal** — editors: enable "spaces".
  2. `: ` after a key starts a value. `key:` alone = nested block or null.
  3. `- ` = list item. Lists of maps are the K8s/Compose norm.
  4. `#` = comment. Quote strings containing `:`, `#`, `*`, leading digits with special meaning (e.g. `"8080:80"` isn't required for mappings but safe), and values like `yes/no/on/off` if you mean strings.
- **Anchors** (`&a` / `*a`) reuse blocks; keep simple until you're fluent.

## Hands-on task

Write and validate a Compose file, then a minimal K8s Deployment:

```yaml
# docker-compose.yml
version: "3.8"          # (modern Compose ignores version; harmless to include)
services:
  web:
    image: nginx:alpine
    ports:
      - "8080:80"
    environment:
      - NGINX_HOST=localhost
```

```yaml
# k8s deployment (preview of Day 10)
apiVersion: apps/v1
kind: Deployment
metadata:
  name: web
spec:
  replicas: 2
  selector:
    matchLabels: { app: web }
  template:
    metadata:
      labels: { app: web }
    spec:
      containers:
        - name: nginx
          image: nginx:alpine
          ports:
            - containerPort: 80
```

Validate before applying:
```bash
docker compose config          # renders + validates compose file
kubectl apply --dry-run=client -f deployment.yaml   # syntax check (Day 10)
python3 -c "import yaml,sys; yaml.safe_load(open('deployment.yaml')); print('YAML OK')"
```

## Remember — common YAML traps

```yaml
# WRONG (tab indent / missing space after colon)
# RIGHT:
key: value
list:
  - item1
  - item2
nested:
  child: value
quoted: "value: with colon"
bool_on: true        # YAML 1.1 treats yes/no/on/off as booleans - quote DB passwords like "yes123" if needed
```

## Top interview Q&A

**Q1. Why is indentation critical in YAML?**
It *is* the structure — JSON-like nesting is expressed purely by spacing. One wrong level silently changes meaning or throws parse errors; tabs are forbidden.

**Q2. Where will you write YAML as a DevOps engineer?**
Kubernetes manifests, Docker Compose, Ansible playbooks/inventory, CI pipelines (Azure/GitHub Actions), Helm values, monitoring rules.

**Q3. Map vs list in YAML?**
Map = `key: value` pairs (associative). List = `- item` sequence. K8s objects are maps containing lists of maps (e.g. `containers:`).

**Q4. `kubectl apply` failed with a YAML error — first debug steps?**
Validate locally (`--dry-run=client`, python yaml load), check tabs vs spaces, missing colon-space, unbalanced quotes/brackets, wrong indent level for list items.

**Q5. Multiline strings?**
Block scalars: `|` keeps newlines, `>` folds them — used for scripts/config embedded in manifests.

## Self-check

- [ ] I wrote a Compose file and `docker compose config` validated it
- [ ] I wrote a Deployment-shaped YAML with correct nesting
- [ ] I can spot tab/indent/colon-space errors visually
- [ ] I know `|` vs `>` for multiline values
