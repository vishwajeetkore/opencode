# Analysis: `30 Days DevOps Shack Interview Preparation` Folder

> **Source analyzed:** [`vishwajeetkore/project_setup` → `30 Days DevOps Shack Interview Preparation/`](https://github.com/vishwajeetkore/project_setup/tree/main/30%20Days%20DevOps%20Shack%20Interview%20Preparation) (private repo)
> **Analyzed on:** 2026-12-18 · **Source commit:** `d6d7227` *"Add files via upload"* (single commit, 2026-12-18 08:50 IST)
> **Method:** GitHub tree/clone inventory + `pdfinfo`/`pdftotext` extraction (page counts, word counts, contents/template counts verified by script)
>
> *This document is an original analysis/summary of the folder's contents — structure, coverage, and quality — not a copy of the PDFs' answer text.*

---

## 1. Executive summary

| Fact | Value |
|---|---|
| Files in folder | **4** (3 PDFs + 1 text file) |
| Total size | 6,249,562 bytes (~6.0 MiB) |
| Total pages (PDFs) | **248** (45 + 103 + 100) |
| Total interview questions covered | **110** (20 + 45 + 45) |
| Extracted text volume | ~51,188 words |
| Actual coverage | **Days 1–3 equivalent only** — Module 1 (DevOps/DevSecOps intro) + Linux Parts 1–2 |
| AWS content | **None** — `AWS.txt` is a 4-byte placeholder (`"hi"`) |

**Verdict in one line:** Excellent *depth and format* for the 3 topics present, but only ~10% of a 30-day programme — the remaining ~27 days (Git, Maven, Jenkins, Docker, Kubernetes, Terraform, Azure, monitoring…) are missing from this folder. Use these PDFs as the primary source for Days 1–3, and cover Days 4–30 with separate study notes (see §7).

---

## 2. File inventory

| # | File (as stored) | Size | Pages | Words (extracted) | Equivalent day | Produced by |
|---|---|---:|---:|---:|---|---|
| 1 | `Module 1 - DevOps and DevSecOps Introduction - Interview Questions.pdf` | 666,156 B | 45 | 9,498 | Day 1 (Module 1) | LibreOffice Writer |
| 2 | `Linux Interview Prep Part 1 - DevOps Shack-1.pdf` | 3,486,824 B | 103 | 21,017 | Day 2 | HeadlessChrome print-to-PDF (Skia) |
| 3 | `Linux Interview Prep Part 2 - DevOps Shack (1).pdf` | 2,096,578 B | 100 | 20,673 | Day 3 | pypdf (processed/merged PDF) |
| 4 | `AWS.txt` | **4 B** | — | 1 word (`hi`) | — (placeholder) | — |

Provenance note: the three PDFs were produced by three different toolchains (LibreOffice, Chrome print, pypdf processing) — consistent with manually downloading/converting a series rather than a single structured export (see §7).

Repository context: `project_setup` is primarily a DevOps *project* repo (3-tier app, Helm charts `productapi-chart`/`ecomm-chart`/`yelpcamp-chart`, Jenkinsfiles, `DB_Setup.sql`). This interview-prep folder is a small study-material subfolder added in one bulk upload.

---

## 3. Per-file analysis

### 3.1 Module 1 — DevOps & DevSecOps Introduction (45 pp., 20 questions)

A concept-first interview guide built around **one running example** (a banking app followed end-to-end). Pedagogically strong: each of the 20 questions answers the *next* one, mirroring how an interviewer chains follow-ups.

**Distribution by topic area:**

| Area | Questions | Range |
|---|---|---|
| Foundations | What DevOps is, the pre-DevOps problem, Waterfall vs Agile vs DevOps, tool/role/culture, lifecycle, a DevOps engineer's day | Q1–6 |
| Continuous Delivery | CI, Delivery vs Deployment, dev→QA→UAT→staging→prod / build-once-promote-many | Q7–9 |
| Infrastructure & Platforms | Servers→VMs→cloud→containers, IaC (Terraform vs Ansible), why Kubernetes, GitOps, monitoring vs observability | Q10–14 |
| DevSecOps | DevSecOps & why now, shift-left vs shift-right, scan placement (secrets/SAST/SCA/IaC/image/DAST) | Q15–17 |
| Release & Measure | Deployment strategies (recreate/rolling/blue-green/canary), end-to-end CI/CD walkthrough, DORA metrics | Q18–20 |

**Per-question template (verified ×20):** *What the interviewer is checking → explanation from scratch → in-our-company example (with real commands/config) → common mistakes → “say this” ~30-second answer → one-line recap.* The closing pages collect all 20 one-line recaps — designed for night-before revision.

**Limits:** breadth over depth — e.g. Terraform/Ansible (Q11), Kubernetes (Q12) and pipeline scans (Q17) are explained conceptually with examples, not taught hands-on. Examples lean GitHub Actions + EKS/`kubectl`, not Azure-native tooling.

### 3.2 Linux Interview Prep — Part 1 (Day 2) (103 pp., 45 questions)

Section distribution:

| Section | Topic | Questions |
|---|---|---:|
| 1 | Linux basics, architecture & boot (incl. anatomy of running `cat`) | Q1–4 |
| 2 | Files, links & searching (inode, hard/soft links, find/grep, pipes) | Q5–15 |
| 3 | Users & permissions (passwd/shadow, sudo, chmod/chown, umask, SUID/SGID/sticky, ACLs) | Q16–30 |
| 4 | Processes & memory (`ps`/`top`, load average, states, zombies/signals, nice, OOM killer) | Q31–41 |
| 5 | Production scenarios | Q42–45 |

**Scenario-titled questions (8 of 45):** disk 100% full, finding a cause in a 2 GB log, “Permission denied” troubleshooting, removing a departed engineer's access, “Too many open files”, “Address already in use” (port ownership), CPU at 100% walkthrough, load 12 with idle CPU. This is the file's biggest strength — it trains *debugging*, not just definitions.

### 3.3 Linux Interview Prep — Part 2 (Day 3) (100 pp., 45 questions)

Explicit continuation of Part 1 (same template, same Ubuntu 24.04 basis, RHEL differences flagged):

| Section | Topic | Questions |
|---|---|---:|
| 1 | Disks, storage & packages (`df` vs `du`, deleted-but-still-full logs, add/mount disk, fstab/UUID, ext4 vs xfs, LVM, swap, apt/dpkg) | Q1–15 |
| 2 | Networking (curl walkthrough, DNS, open ports, TCP vs UDP, ping/traceroute, refused vs timeout, ufw/iptables) | Q16–23 |
| 3 | SSH & remote access (key auth, hardening, bastion/ProxyJump/SSM, scp vs rsync, port forwarding, publickey-denied, DB-reachability scenario) | Q24–30 |
| 4 | systemd, logs & cron (units, systemctl, writing your own service, journalctl, `/var/log`, logrotate, cron syntax, timer vs cron) | Q31–40 |
| 5 | Configuration & production scenarios (env/secrets, sysctl, time sync, unexpected reboot forensics, nginx 502 walkthrough) | Q41–45 |

**Scenario-titled questions (8 of 45):** deleted-14 GB-but-disk-full, grow root disk to 50 GB without downtime, apt lock-frontend stuck, app-can't-reach-database, service-fails-to-start, works-manually-fails-from-cron, unexpected reboot investigation, and the final nginx 502 capstone.

### 3.4 `AWS.txt` — empty placeholder

4 bytes containing only `hi`. Despite the filename, there is **zero AWS content** in the folder. Either a test upload or a file to be filled later — as-is it is misleading in a directory listing.

---

## 4. Coverage vs. a 30-day programme

Mapping against the DevOps Shack “30 Days” syllabus (DevOps → Maven → Tomcat → Jenkins → SonarQube → OWASP → Nexus → Docker → YAML → Kubernetes → Azure DevOps → Pipelines → Artifacts → ACR → AKS → Ansible → Terraform → Terraform+Azure → Azure DevOps+Terraform → IaC best practices → monitoring → ELK → orchestration → serverless → cloud-native → testing → releases → culture → scaling → case studies):

| Syllabus block | Present in this folder? |
|---|---|
| Day 1-equivalent: DevOps/DevSecOps foundations | ✅ **Deep** (Module 1, 20 Qs incl. CI/CD, IaC concept, K8s rationale, scans, DORA) |
| Linux (foundation, Days 2–3 of this interview series) | ✅ **Deep** (90 Qs, 16 scenario questions) — deeper than the 30-day course's own scope |
| Maven, Tomcat, Jenkins, SonarQube (hands-on) | ❌ Missing (only pipeline-stage mentions inside Module 1 Q17/Q19) |
| OWASP/Trivy, Nexus | ⚠️ Mentioned as scan/artifact concepts only (Module 1 Q17); no dedicated guide |
| Docker, YAML, Kubernetes (hands-on) | ⚠️ Conceptual only (Module 1 Q10/Q12); no Dockerfile/manifest labs |
| Azure DevOps, Pipelines, Artifacts, ACR, AKS | ❌ Missing |
| Ansible, Terraform (hands-on) | ⚠️ One conceptual comparison question (Module 1 Q11); no labs |
| Monitoring/observability depth, ELK, serverless, orchestration, culture/scaling | ⚠️ One question each at most (Module 1 Q14/Q20); no dedicated material |
| AWS (any topic) | ❌ **Absent** — `AWS.txt` is empty |
| Git | ❌ Missing as a dedicated topic (referenced via GitOps Q13 only) |

**Scorecard:** Completeness ≈ **3/30 days (~10%)** · Depth on covered topics: **high** · Hands-on/lab material in folder: **none** (all prose PDFs) · Cloud coverage: **none**.

---

## 5. Strengths

1. **Consistent interview-proof template** — every one of the 110 questions follows *checking → explanation → production example → common mistakes → say-this answer → recap*. Candidates can revise by reading only the “say this” + recap pages.
2. **Scenario training, not trivia** — 16 of 90 Linux questions are titled production scenarios (disk-full, 502s, cron-vs-manual failures, departed-engineer access removal…), mirroring real junior-engineer on-call interviews.
3. **Narrative coherence** — Module 1's single banking-app storyline makes 20 abstract answers memorable and chainable, exactly how interviewers probe follow-ups.
4. **Real commands, real output** — Ubuntu 24.04 terminal output and runnable commands throughout the Linux guides; RHEL divergences (dnf, `/var/log/secure`) are flagged rather than ignored.
5. **Spiral curriculum** — Part 1 basics → Part 2 storage/networking/SSH/systemd builds cumulatively; overlaps (disk-full, logs) recur at higher depth, which suits revision.
6. **Born-digital, extractable PDFs** — text is selectable/searchable (verified: full text extraction works), A4, print-ready.

## 6. Weaknesses & risks

1. **Completeness illusion** — folder name promises 30 days; content stops at Day 3. Anyone relying on this folder alone would be unprepared for Git/Maven/Jenkins/Docker/K8s/Terraform/Azure/AWS interviews.
2. **Empty `AWS.txt`** (4 bytes) — misleading filename; delete it or replace with real notes.
3. **No hands-on artifacts** — no labs, code, or exercises; interview questions that ask “show me” (write a Dockerfile/Jenkinsfile/manifest) can't be practised from these PDFs alone.
4. **No index/README inside the folder** — a reader landing on GitHub sees 4 cryptic filenames, two with download-collision suffixes (`-1`, `(1)`) suggesting files were uploaded from a local *Downloads/* folder without renaming. Day numbering is also inconsistent: “Module 1” vs “Day 2/Day 3” vs folder name “30 Days”.
5. **Single bulk-upload commit** (`d6d7227`, “Add files via upload”) — no history of corrections/additions per topic; future updates will be hard to review.
6. **Overlap without cross-references** — disk-full/logs/permissions themes recur across Parts 1–2 and Module 1 (Q11/Q17) without pointers; efficient for revision, wasteful if read linearly cover-to-cover.
7. **Cloud gap in a cloud-heavy market** — Azure/AWS appear only as examples; nothing on subscriptions, VNets, AKS, IAM, or cost — the exact areas the Azure Lab 1–10 set elsewhere in this repo covers.

---

## 7. Recommended study order using this folder

| Study days | Use this folder's PDFs | Notes |
|---|---|---|
| 1 | Module 1 — read all 20 “say this” + recaps aloud | Map each answer to the lifecycle stage/tool it belongs to |
| 2 | Linux Part 1 (45 Qs, type every command yourself) | Keep a personal Linux command notebook from the examples |
| 3 | Linux Part 2 (45 Qs, redo scenario walkthroughs out loud) | Re-attempt the 16 scenario questions without reading |
| 4–30 | *(nothing in source folder — to be created/collected)* | One topic per day: Git → Maven/Tomcat → Jenkins → Sonar/security → Nexus → Docker → YAML → Kubernetes → Azure (DevOps/Pipelines/Artifacts/ACR/AKS) → Ansible/Terraform → monitoring/logs → serverless → testing/releases → culture/scaling → mock interview |
| Night before interview | Module 1 recap page (p.44) + Linux recap pages | Speak the 110 “say this” answers in short form |

In short: **these PDFs = depth for Days 1–3 only.** A complete 30-day preparation still needs Days 4–30 material, which this folder does not contain yet.

## 8. Recommended fixes for the source folder in `project_setup`

1. Rename files with day prefixes and clean suffixes, e.g. `Day-01-Module-1-DevOps-DevSecOps.pdf`, `Day-02-Linux-Part-1.pdf`, `Day-03-Linux-Part-2.pdf` (drop `-1`, `(1)`).
2. Delete `AWS.txt` or replace it with real AWS notes; never commit placeholder files.
3. Add a `README.md` index in the folder: day → file → topics → status (done/planned), linking the preplanner used to track remaining modules.
4. Add remaining modules in the same per-question template (Git, Maven, Jenkins, Docker, Kubernetes, Terraform, Azure, monitoring) — or link out to notes instead of PDFs.
5. Add `.md` companions (even short summaries) next to PDFs so the repo is Grep/GitHub-search friendly; large binary PDFs alone make review/diff impossible.
6. Commit per-topic (“Add Day 4 Jenkins notes”) instead of bulk “Add files via upload”, so corrections are reviewable.

---

## 9. Bottom line

| Dimension | Rating |
|---|---|
| Teaching format & interview technique | ⭐⭐⭐⭐⭐ (110 questions, uniform template, say-this answers + recaps) |
| Depth on covered topics (DevOps intro, Linux) | ⭐⭐⭐⭐⭐ (248 pages; 16 production scenarios) |
| Completeness vs “30 Days” title | ⭐☆☆☆☆ (3 of 30 days present; AWS file empty) |
| Hands-on / lab material | ⭐☆☆☆☆ (none — reading-only) |
| Repo hygiene (naming, index, history) | ⭐⭐☆☆☆ (bulk upload, `(1)`/`-1` suffixes, no README) |

**Use it as an excellent Days 1–3 core — then create/cover the remaining 27 days (Git → Maven → Jenkins → Docker/K8s → Terraform → Azure → monitoring → mock interview) with separate study material, none of which exists in this folder yet.**
