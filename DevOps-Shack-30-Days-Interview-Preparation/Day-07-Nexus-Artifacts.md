# Day 7: Artifacts & Nexus Repository Manager

**Goal:** Explain why builds publish artifacts (not just files) and push/pull a Maven artifact through Nexus.

## Learn (brief)

- **Artifact** = immutable build output with coordinates: `groupId:artifactId:version` (e.g. `com.example:myapp:1.0-SNAPSHOT`). Once a **release** version is published it never changes — fixes mean a new version number.
- **Why a repo manager (Nexus/Artifactory)?** Single source of truth, caching of Maven Central (faster, offline-capable), access control, retention/audit. Developers/jenkins pull deps from Nexus; builds **deploy** finished artifacts back.
- **Repository types:**
  - **hosted** — you deploy artifacts here (maven-releases, maven-snapshots)
  - **proxy** — caches upstream (Maven Central) transparently
  - **group** — merges hosted+proxy behind one URL (`maven-public`) — this is what clients actually use
- **SNAPSHOT vs RELEASE:** `1.0-SNAPSHOT` = work in progress, mutable, timestamped builds. `1.0.0` = frozen release. CI publishes snapshots; release pipelines publish releases.

## Hands-on task

```bash
# Run Nexus via Docker, open http://localhost:8081 (admin/admin123 on first run -> change it)
docker run -d --name nexus -p 8081:8081 sonatype/nexus3

# In your Maven project settings.xml (~/.m2/settings.xml), point to the group:
#   <mirror><id>nexus</id><mirrorOf>*</mirrorOf><url>http://localhost:8081/repository/maven-public/</url></mirror>
# and add deploy credentials under <servers> for id: nexus-releases / nexus-snapshots

mvn deploy        # publishes artifact to Nexus hosted repo
mvn dependency:resolve   # (next clean machine) pulls deps through Nexus proxy
```

Verify in the Nexus UI: *Browse → maven-releases → your groupId path → version folder contains .jar/.pom.*

## Remember

```xml
<!-- pom.xml distributionManagement -->
<distributionManagement>
  <repository><id>nexus-releases</id><url>http://localhost:8081/repository/maven-releases/</url></repository>
  <snapshotRepository><id>nexus-snapshots</id><url>http://localhost:8081/repository/maven-snapshots/</url></snapshotRepository>
</distributionManagement>
```
Key = `settings.xml` server **id must match** the pom id, or deploy gives 401.

## Top interview Q&A

**Q1. Why not just store jars on a shared folder / Git?**
No versioning integrity, no metadata/dependency resolution, no access control or audit, binaries bloat Git. A repo manager gives immutable, coordinate-addressed artifacts with a single URL for consumers.

**Q2. Snapshot vs release — when each?**
SNAPSHOT = mutable development builds during a sprint cycle. RELEASE = frozen, versioned, promoted to production; never overwritten.

**Q3. What does the proxy repo do?**
On cache miss it fetches from upstream (Maven Central), stores it, and serves locally afterwards — faster builds, resilience if upstream is down, and network policy control.

**Q4. Deploy fails with 401 Unauthorized?**
Credentials missing/wrong in `~/.m2/settings.xml`, or `<server><id>` doesn't match `distributionManagement` id. Fix settings, retry.

**Q5. Nexus vs Azure Artifacts / registry for Docker images?**
Same concept: Nexus/Artifactory = language packages (Maven/npm/...). Docker images go to a **container registry** (Docker Hub, ACR Day 14, ECR) — Nexus can also host Docker repos, but dedicated registries are the norm.

## Self-check

- [ ] Nexus running; I deployed an artifact with `mvn deploy` and found it in the UI
- [ ] I can explain hosted vs proxy vs group repos
- [ ] I can explain SNAPSHOT vs RELEASE with an example
- [ ] I fixed/know the settings.xml ↔ pom.xml id matching rule
