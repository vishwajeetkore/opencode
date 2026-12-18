# Day 23: Infrastructure Orchestration (Beyond Kubernetes)

**Goal:** Compare orchestrators (Kubernetes, Nomad, Swarm, ECS) and explain when each fits; basic Nomad job workflow.

## Learn (brief)

- **Orchestration** = scheduling workloads onto machines + self-healing + scaling + networking — Kubernetes is the standard, not the only option.
- **HashiCorp Nomad:** lightweight, single-binary scheduler for containers **and** non-container workloads (binaries, VMs), federatable across regions, simpler ops than K8s. Consul (service discovery) integrates natively.
- **Docker Swarm:** Docker-native clustering — simplest, smaller ecosystem than K8s.
- **Cloud-native ECS/EKS/AKS:** managed control planes (Day 15 AKS) — pick K8s portability vs ECS simplicity on AWS.
- **Placement concepts (any orchestrator):** binpacking vs spreading, constraints/affinity (node pools, AZs), rolling/batch jobs, scaling, health checks, service discovery, secrets/config injection.

## Hands-on task

Try Nomad dev mode (single binary, in-memory):

```bash
nomad agent -dev                       # dev server+client on http://localhost:4646
nomad job init -short                  # generates example job (example.nomad)
nomad job run example.nomad
nomad job status example
nomad alloc logs <alloc-id>            # follow task logs
nomad job scale example 3              # count=3 (if job defines it)
nomad job stop example                 # cleanup
# Open UI http://localhost:4646 to see allocations/nodes visually
```

Minimal Nomad job shape (contrast with a K8s Deployment — same intent):
```hcl
job "web" {
  datacenters = ["dc1"]
  group "web" {
    count = 2
    task "nginx" {
      driver = "docker"
      config { image = "nginx:alpine", ports = ["http"] }
      resources { network { port "http" { static = 8080 } } }
    }
  }
}
```

## Remember — comparison table for interviews

| Orchestrator | Strength | Trade-off |
|---|---|---|
| Kubernetes | Ecosystem, portability, hiring pool | Complexity, learning curve |
| Nomad | Lightweight, multi-workload, simple ops | Smaller ecosystem |
| Swarm | Docker-native simplicity | Fewer features, shrinking adoption |
| ECS (AWS) | AWS-simple, Fargate | AWS-locked |

## Top interview Q&A

**Q1. Kubernetes vs Nomad — decision factors?**
Scale/ecosystem/compliance needs, existing skills, type of workloads (containers only vs mixed batch/binaries), operational appetite. Nomad often chosen by HashiCorp-stack orgs wanting simplicity; K8s when ecosystem/portability matters.

**Q2. What problems does any orchestrator solve?**
Scheduling placement, failure recovery/rescheduling, scaling, rolling deployments, service discovery/load-balancing, secrets/config distribution.

**Q3. Scheduling: binpack vs spread?**
Binpack=pack efficiently (cost). Spread=distribute across nodes/AZs (resilience). Constraints (GPU nodes, AZ pinning, taints/tolerations in K8s) refine placement.

**Q4. Batch vs service jobs?**
Services = long-running, always-on replicas. Batch = finite jobs (ETL, nightly reports) run-to-completion with different retry/placement rules.

**Q5. Why standardise on AKS/EKS managed K8s over self-hosted?**
Control plane HA/upgrades managed, integration with cloud IAM/VNET, less etcd/API babysitting — you keep workload ownership (Day 15 node-pool costs are the trade-off to manage).

## Self-check

- [ ] I ran a Nomad dev job and viewed allocs in the UI
- [ ] I can compare K8s/Nomad/Swarm/ECS in a 4-row table from memory
- [ ] I can explain binpack vs spread + constraints
- [ ] I know batch vs service scheduling differences
