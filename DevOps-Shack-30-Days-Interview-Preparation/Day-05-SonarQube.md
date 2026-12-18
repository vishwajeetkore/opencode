# Day 5: SonarQube (Code Quality Gate)

**Goal:** Explain what SonarQube checks, run a scan from Jenkins/Maven, and fail builds on a quality gate.

## Learn (brief)

- **SonarQube** = static analysis platform. It scans code for **bugs, vulnerabilities, code smells, duplicated code, and test coverage**, then shows a dashboard with a **Quality Gate** (pass/fail policy).
- **Quality Gate concept:** e.g. "No critical bugs, coverage ≥ 80%, new code duplicated < 3%". If the gate fails, the Jenkins pipeline stage fails → bad code doesn't reach production.
- **Quality Profile** = the rule set. **Quality Gate** = the thresholds. Keep them separate in interviews.
- **Coverage ≠ quality:** coverage = % of code executed by tests; Sonar also checks complexity, security hotspots, maintainability.
- Typical pipeline placement: **Build → Unit tests → Sonar scan → Quality gate → Deploy**.

## Hands-on task

1. Run SonarQube locally (Docker):
   ```bash
   docker run -d --name sonarqube -p 9000:9000 sonarqube:lts-community
   # open http://localhost:9000  (first login: admin/admin -> change password)
   ```
2. Install Sonar Scanner plugin in Jenkins + configure server in *Manage Jenkins → System* (URL `http://localhost:9000`, token from SonarQube: My Account → Security).
3. Add a stage to yesterday's Jenkinsfile:
   ```groovy
   stage('SonarQube Analysis') {
       steps {
           withSonarQubeEnv('SonarServer') {
               sh 'mvn -B sonar:sonar -Dsonar.projectKey=myapp'
           }
       }
   }
   stage('Quality Gate') {
       steps { waitForQualityGate abortPipeline: true }
   }
   ```
4. Run the pipeline; open the SonarQube project dashboard and read Bugs/Vulnerabilities/Coverage.

## Remember

```bash
mvn sonar:sonar -Dsonar.projectKey=myapp -Dsonar.host.url=http://localhost:9000 -Dsonar.login=<token>
# sonar-project.properties alternative for non-Maven projects:
# sonar.projectKey=myapp / sonar.sources=src
```

## Top interview Q&A

**Q1. What is SonarQube and where does it sit in CI/CD?**
A code-quality/security analysis server run after build+tests; it reports bugs, vulnerabilities, smells, duplication, and coverage, and gates the pipeline via Quality Gate pass/fail.

**Q2. Quality Gate vs Quality Profile?**
Gate = pass/fail thresholds (e.g. coverage ≥80%). Profile = which rules are active. Gates decide *whether* you may deploy; profiles decide *what* is checked.

**Q3. Coverage vs code quality?**
Coverage measures how much code tests execute. Quality also includes correctness bugs, security issues, complexity, and smells — 100% coverage can still be bad code.

**Q4. Pipeline failed at "Quality Gate" — what do you do?**
Open the SonarQube dashboard for that scan, fix the highest-severity issues on your branch (especially *new code* conditions), re-run. Don't just lower the gate to make it pass.

**Q5. How do you exclude files from analysis?**
`sonar.exclusions` in `sonar-project.properties` or the Maven plugin config (generated code, vendored JS, etc.) — exclude deliberately, not to hide problems.

## Self-check

- [ ] SonarQube running; I scanned a project and read the dashboard
- [ ] Jenkins has a Sonar stage + an enforced Quality Gate
- [ ] I can explain gate vs profile, coverage vs quality
- [ ] I edited a bug in code and saw the issue count change after re-scan
