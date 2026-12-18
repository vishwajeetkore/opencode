# Day 10: Kubernetes (K8s) Fundamentals

**Goal:** Explain cluster anatomy and run a Deployment + Service with kubectl, including a rolling update and rollback.

## Learn (brief)

- **Kubernetes** orchestrates containers across machines: scheduling, self-healing (restart/reschedule failed containers), scaling, rolling updates, service discovery — declarative YAML in, desired state enforced.
- **Cluster anatomy:**
  - **Control plane:** API server (front door), scheduler (places pods), controller-manager, etcd (state store). Managed in AKS (Day 15).
  - **Worker nodes:** **kubelet** (runs pods), **container runtime** (containerd), **kube-proxy** (networking).
- **Core objects:**
  - **Pod** — smallest unit; one (rarely a few sidecar) containers sharing network/storage. Ephemeral — never edit a pod directly in prod.
  - **Deployment** — manages ReplicaSet of pods: desired replicas, rolling update, rollback history.
  - **Service** — stable IP/DNS for pods (ClusterIP internal, NodePort, LoadBalancer external).
  - **ConfigMap/Secret** — config & sensitive data. **PVC** — persistent storage request.
  - **Namespace** — logical partition inside a cluster.
- **kubectl** is the CLI: `apply -f` (declarative), `get`, `describe` (events!), `logs`, `exec`, `rollout`.
- Labels/selectors glue objects: Deployment's selector must match pod template labels or nothing scales.

## Hands-on task

Use any cluster (minikube/kind locally, or AKS Day 15). Apply the Day-9 Deployment + a Service:

```bash
kubectl create deployment web --image=nginx:alpine --replicas=2   # imperative shortcut
kubectl expose deployment web --port=80 --type=NodePort           # Service: stable endpoint
kubectl get pods,deploy,svc                                       # everything at a glance
kubectl describe deployment web                                   # events tell the truth
minikube service web --url 2>/dev/null || kubectl port-forward svc/web 8080:80
curl http://localhost:8080                                        # nginx welcome page

# Scale + rolling update + rollback:
kubectl scale deployment web --replicas=3
kubectl set image deployment/web nginx=nginx:1.27-alpine
kubectl rollout status deployment/web
kubectl rollout undo deployment/web                               # rollback demo
kubectl delete deployment web svc/web                             # cleanup
```

## Remember

```bash
kubectl get pods -o wide        # which node / pod IP
kubectl logs <pod>              # app logs (add -f to follow, --previous after crash)
kubectl exec -it <pod> -- sh    # shell inside pod
kubectl describe pod <pod>      # events: ImagePullBackOff? CrashLoopBackOff? -> fix here first
```

## Top interview Q&A

**Q1. Pod vs container vs Deployment?**
Container runs in a Pod (1+ per pod, shared network). Deployment owns Pods via a ReplicaSet and guarantees N healthy replicas + rolling updates. You deploy Deployments, never bare pods (except debugging).

**Q2. Control plane vs worker node duties?**
Control plane decides *where/what* (scheduling, state in etcd, API). Workers *run* the workloads (kubelet + runtime + proxy report status back).

**Q3. Service types?**
ClusterIP (internal only, default), NodePort (NodeIP:31000-ish range — dev/demos), LoadBalancer (cloud LB, prod entry), ExternalName (DNS alias).

**Q4. Pod stuck in CrashLoopBackOff / ImagePullBackOff — debug?**
`kubectl describe pod` events first (events state the reason), then `kubectl logs --previous`. Pull errors = wrong image name/tag or private registry auth; crashloop = app exits immediately (check logs/startup command).

**Q5. Rolling update & rollback mechanics?**
Deployment updates pods gradually keeping availability (maxSurge/maxUnavailable), old ReplicaSet retained → `kubectl rollout undo` reverts instantly.

## Self-check

- [ ] I deployed nginx, exposed it, and curled a 200 response
- [ ] I scaled replicas up/down with `kubectl scale`
- [ ] I did `rollout status`, `set image`, and `rollout undo`
- [ ] I used `describe` events to explain a pending/crashing pod
