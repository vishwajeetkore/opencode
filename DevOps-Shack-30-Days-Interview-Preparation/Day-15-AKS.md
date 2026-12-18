# Day 15: Azure Kubernetes Service (AKS)

**Goal:** Create an AKS cluster attached to ACR, deploy your image with a LoadBalancer Service, and verify it from outside.

## Learn (brief)

- **AKS** = managed Kubernetes on Azure: control plane managed by Azure (free tier available), you pay for worker **node VMs**. Clusters run system/user node pools, support autoscaling, Azure CNI networking, ingress, monitoring (Container Insights).
- **Hands-free auth with ACR:** `--attach-acr` grants kubelet identity `AcrPull` (Day 14) — pods pull private images with no imagePullSecrets.
- Versions: pin a supported K8s version at creation; upgrade deliberately (`az aks upgrade`), don't let clusters drift past support.
- Entry points: **LoadBalancer Service** (quick) or **Ingress** (host/path routing + TLS — prod standard). Same manifests as Day 10.

## Hands-on task

```bash
# 1) Cluster attached to your ACR (reuse Day-14 registry name):
az aks create -g acr-lab-rg -n aks-interview \
  --node-count 2 --node-vm-size Standard_B2s \
  --attach-acr mylabregistry<unique> \
  --generate-ssh-keys

# 2) Connect kubectl:
az aks get-credentials -g acr-lab-rg -n aks-interview
kubectl get nodes -o wide

# 3) Deploy the Day-14 image:
cat <<'EOF' | kubectl apply -f -
apiVersion: apps/v1
kind: Deployment
metadata: { name: myapp }
spec:
  replicas: 2
  selector: { matchLabels: { app: myapp } }
  template:
    metadata: { labels: { app: myapp } }
    spec:
      containers:
      - name: myapp
        image: mylabregistry<unique>.azurecr.io/myapp:1.0.0
        ports: [{ containerPort: 80 }]
---
apiVersion: v1
kind: Service
metadata: { name: myapp }
spec:
  type: LoadBalancer
  selector: { app: myapp }
  ports: [{ port: 80, targetPort: 80 }]
EOF

kubectl rollout status deployment/myapp
kubectl get pods,svc -o wide
EXTERNAL_IP=$(kubectl get svc myapp -o jsonpath='{.status.loadBalancer.ingress[0].ip}')
curl http://$EXTERNAL_IP          # your app page?
# cleanup when done (AKS bills for nodes):
az group delete -n acr-lab-rg -y  # only if this RG was created just for AKS/ACR labs
```

## Remember

```bash
az aks show -g <rg> -n <cluster> -o table        # version, node pools, provisioning state
az aks scale -g <rg> -n <cluster> -c 3           # change node count (bill!)
kubectl get events --sort-by=.lastTimestamp      # newest events first
```

## Top interview Q&A

**Q1. AKS vs self-managed K8s?**
AKS: Azure manages control plane health/upgrades of the API/etcd layer; you manage node pools, networking choices, workloads. Self-managed (kubeadm/minikube): you own everything — great for learning, heavy for prod.

**Q2. How does AKS authenticate to ACR without secrets?**
`--attach-acr` assigns AcrPull to the kubelet managed identity; kubelet obtains tokens automatically. No imagePullSecret, rotation handled by Azure.

**Q3. Service type LoadBalancer vs Ingress?**
LoadBalancer = one cloud LB per Service (simple, cost per service). Ingress = one L7 entry routing many services by host/path with TLS — fewer LBs, richer routing.

**Q4. Pod ImagePullBackOff on AKS — first checks?**
Image ref correct (`<registry>.azurecr.io/...:tag` exists — `az acr repository show-tags`), ACR attached (`az aks show` → identity/acr), registry firewall allows cluster egress (private registry networking caveats).

**Q5. Cluster cost control?**
Right-size node VM SKU/count, autoscaler (cluster-autoscaler) with min/max, stop/delete dev clusters (AKS nodes bill while running), use spot/system pools appropriately.

## Self-check

- [ ] AKS cluster created attached to ACR; `kubectl get nodes` healthy
- [ ] Deployment pulled the private image with **no** pull secret
- [ ] LoadBalancer external IP served the app via curl
- [ ] I deleted/stopped the cluster resources after the lab
