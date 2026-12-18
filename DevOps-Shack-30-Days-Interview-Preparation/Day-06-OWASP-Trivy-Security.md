# Day 6: Security Scanning — OWASP Dependency-Check & Trivy

**Goal:** Scan dependencies and container images for CVEs in the pipeline and know how to respond to findings.

## Learn (brief)

- **OWASP Dependency-Check:** scans your project's **third-party libraries** (jars/npm packages…) against the CVE (NVD) database and reports known vulnerabilities per dependency, with severity (CVSS). Runs during build (Maven/Gradle plugin).
- **Trivy (by Aqua):** modern all-in-one scanner — OS packages + app deps in **container images**, filesystems, repos, and Kubernetes. Famous for simple CLI + fast scans + SBOM export.
- **CVE** = public vulnerability ID (e.g. CVE-2021-44228 Log4Shell). **Severity:** Critical/High/Medium/Low.
- **Shift-left:** scan as early as possible (deps at build, image before push, cluster in prod).
- **Fix workflow:** upgrade the vulnerable library/image base → re-scan → gate pipeline on *Critical* findings (don't block everything or devs bypass it).

## Hands-on task

```bash
# OWASP in a Maven project (add plugin, then run):
mvn org.owasp:dependency-check-maven:check
# -> report at target/dependency-check-report.html

# Trivy image scan (pull any sample image):
trivy image nginx:latest
trivy image --severity HIGH,CRITICAL --exit-code 1 myapp:latest   # CI gate style

# Filesystem scan of a repo checkout:
trivy fs .
```

Add a Jenkins stage whose failure threshold is: **any CRITICAL → fail**. Read one finding fully: CVE id, package, fixed version → upgrade that dependency.

## Remember

```bash
trivy image <image:tag>                 # base image + OS pkgs + app deps
trivy fs .                              # scan working directory / IaC files
trivy image --format template ...       # machine-readable reports (JSON/SARIF) for dashboards
mvn dependency-check:check              # OWASP (Java/Maven)
```

## Top interview Q&A

**Q1. OWASP Dependency-Check vs SonarQube vs Trivy?**
SonarQube = your *own code* quality/security issues. OWASP = known CVEs in your *libraries* (build time). Trivy = CVEs in *images/filesystems/clusters* including OS packages. All three are complementary gates.

**Q2. What is a CVE and CVSS?**
CVE = standardized public ID for a vulnerability. CVSS = severity score (0–10) used to prioritise fixes.

**Q3. Trivy found a critical in your Docker image — steps?**
Identify affected package → upgrade base image or library to the fixed version → rebuild → re-scan to confirm clean → only then push/deploy. Pin base images and rebuild regularly.

**Q4. Why scan images in CI instead of only in production?**
Shift-left: vulnerabilities caught pre-push are cheap; scanning only prod is late and forces emergency rebuilds.

**Q5. False positives / unfixed vulnerabilities?**
Use `.trivyignore`/suppressions sparingly with justification + expiry; many image CVEs show "fixed version: none" (upstream hasn't patched) — mitigate by rebuilding on newer base or accepting risk documented, not by ignoring silently.

## Self-check

- [ ] I ran OWASP on a Maven project and opened the HTML report
- [ ] I scanned an image with Trivy and found its severity counts
- [ ] I upgraded one vulnerable dependency/base and re-scanned clean
- [ ] I can explain Sonar vs OWASP vs Trivy in one line each
