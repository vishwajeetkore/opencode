# Day 13: Azure Artifacts (Package Feeds)

**Goal:** Use a private Azure Artifacts feed for Maven/npm/NuGet packages instead of public registries, from pipeline and locally.

## Learn (brief)

- **Azure Artifacts** = private package hosting inside Azure DevOps: **Universal Packages** (any files), **Maven/NPM/NuGet/PyPI** feeds with upstream sources.
- **Feed** = collection of packages; **upstream source** = proxy + cache of a public registry (Maven Central etc.) merged into the feed. Consumers point at the feed URL only.
- **Views** (release views) control which source feed a package can be consumed/promoted from — promote to a gated view after pipeline checks pass.
- Publish from pipelines (`PublishPackage`/`mvn deploy` to feed), consume in builds with authenticated feed URL (PAT/service connection/feed permission).
- Retention policies prune old versions automatically.

## Hands-on task

1. Azure DevOps project → **Artifacts → New Feed** `interview-feed` (Upstream sources: Maven Central ON).
2. **Connect to feed** shows the Maven snippet. For Maven, create/edit `settings.xml`:
   ```xml
   <servers><server><id>interview-feed</id>
     <configuration><basicAuth><username>any</username>
       <password><![CDATA[PASTE_PAT]]></password></basicAuth></configuration>
   </server></servers>
   <mirrors><mirror><id>interview-feed</id><mirrorOf>*</mirrorOf>
     <url>https://pkgs.dev.azure.com/<org>/<project>/_packaging/interview-feed/maven/v1</url>
   </mirror></mirrors>
   ```
   (Copy the exact URL/PAT from the **Connect to feed** dialog in your org.)
3. Publish a sample package:
   ```bash
   mvn deploy -DaltDeploymentRepository=interview-feed::default::<feed-url-from-dialog>
   # or Universal Package:
   az artifacts universal publish --organization https://dev.azure.com/<org> --feed interview-feed \
     --name myapp --version 1.0.0 --description "lab pkg" --path ./target
   ```
4. Browse the feed UI; bump version and republish to see version listing.

## Remember

```bash
# Auth: Personal Access Token (PAT) scoped to Packaging (read/write) — store as pipeline secret
# Consume in pipeline: feed URL + PAT variable; never commit PAT to repo
# Views: default "@local" (your feed) vs upstream "@maven-central" merged view
```

## Top interview Q&A

**Q1. What is Azure Artifacts?**
Private, authenticated package feeds (Maven/NPM/NuGet/PyPI/Universal) with upstream proxying, integrated permissions with Azure DevOps pipelines.

**Q2. Hosted vs upstream source?**
Hosted = packages *you* publish. Upstream = Azure proxies/caches public registry packages so one feed URL serves both.

**Q3. Why private feeds over Maven Central direct?**
Central = public + mutable risk. Private feed = audit, access control, pinning of approved versions, resilience if upstream is down/changed, and internal packages aren't public at all.

**Q4. How do pipelines authenticate to a feed?**
PAT or pipeline identity (`$(System.AccessToken)`/feed permissions for build service), variables/secrets — never hardcode tokens in source.

**Q5. Views/promotion concept?**
A view is a filtered lens over a feed (e.g. `release` view). Promotion moves packages between views after gates (scan/approval) — consumption can be restricted to release view.

## Self-check

- [ ] I created a feed with an upstream source enabled
- [ ] I published a Universal Package (or Maven artifact) to it
- [ ] A build/local `mvn` consumed a dependency through my feed
- [ ] I can explain hosted vs upstream and view promotion
