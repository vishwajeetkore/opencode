# Day 2: Maven (Build Automation for Java)

**Goal:** Explain Maven's lifecycle and build a Java project into a deployable `.war`/`.jar`, skipping tests when needed.

## Learn (brief)

- **Maven** = build automation + dependency management for Java projects. You describe the project in **`pom.xml`**; Maven downloads libraries (dependencies) automatically from Maven Central (or your Nexus).
- **pom.xml parts:** `groupId` (org), `artifactId` (project), `version`, `packaging` (jar/war), `<dependencies>`, `<build><plugins>`, properties.
- **Maven lifecycle (phases in order):** `validate → compile → test → package → verify → install → deploy`
  - `compile` — compile sources; `test` — run unit tests; `package` — create jar/war; `install` — put artifact in local `~/.m2/repository`; `deploy` — publish to remote repo (Nexus).
- **Local repository:** `~/.m2/repository` on your machine. Remote = Maven Central / Nexus.
- **`clean`** is a separate goal: deletes `target/` for a fresh build. `mvn clean install` = clean + up to install phase.

## Hands-on task

```bash
mvn -v                              # check Maven installed
# in your Java project folder (contains pom.xml):
mvn clean install                   # full build with tests
mvn clean package -DskipTests       # faster build, skip unit tests
ls target/                          # see the generated .war/.jar
```

If no project: `mvn archetype:generate` (interactive template) or use any sample GitHub Java repo.

## Remember

```bash
mvn clean compile      # only compile
mvn test               # compile + unit tests
mvn package            # compile + test + create jar/war
mvn install            # + copy to local ~/.m2 repo
mvn deploy             # + upload to Nexus/remote repo
mvn dependency:tree    # see dependency graph (great interview demo)
```

`pom.xml` skeleton:
```xml
<project>
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.example</groupId>
  <artifactId>myapp</artifactId>
  <version>1.0.0</version>
  <packaging>war</packaging>
  <dependencies> ... </dependencies>
</project>
```

## Top interview Q&A

**Q1. What is Maven and why use it?**
A build tool that automates compilation, testing, packaging, and dependency resolution for Java projects using a declarative `pom.xml`, so every developer builds identically.

**Q2. Lifecycle phases in order?**
validate, compile, test, package, verify, install, deploy. Running a later phase runs all earlier ones.

**Q3. `clean install` vs `clean package -DskipTests`?**
`install` also copies the artifact to the local `~/.m2` repo for use by other local projects; `-DskipTests` skips test execution (faster, riskier — use only when tests run in a separate pipeline stage).

**Q4. What is `pom.xml`? What are groupId/artifactId/version (GAV)?**
The project descriptor: identity (GAV coordinates), dependencies, plugins, build settings. GAV uniquely identifies an artifact in any repo.

**Q5. Dependency conflict / version override?**
Maven resolves nearest definition by default; override by declaring the wanted version directly, or managing versions centrally in `<dependencyManagement>` so all modules share one version.

## Self-check

- [ ] I can recite the lifecycle phases in order
- [ ] I built a project with `mvn clean install` and found the artifact in `target/`
- [ ] I can explain local vs remote repository and `~/.m2`
- [ ] I can skip tests intentionally and say why that's risky in CI
