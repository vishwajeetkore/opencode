# Day 4: Jenkins (CI/CD Automation Server)

**Goal:** Run Jenkins, connect a Git repo, and write a Pipeline (Jenkinsfile) that builds with Maven and deploys a WAR.

## Learn (brief)

- **Jenkins** = open-source automation server. Its job: run your **pipeline** automatically on every commit — checkout → build → test → (later: scan) → deploy.
- **Job vs Pipeline:** a Pipeline is code-defined flow in a **Jenkinsfile** stored in your repo (versioned, reviewable). Prefer **Declarative Pipeline** syntax (`pipeline { agent any stages { ... } }`) over old scripted/Groovy style in interviews.
- **Stages** = logical steps (`Checkout`, `Build`, `Test`, `Deploy`). Failure stops the pipeline; post actions (`success/failure/always`) send notifications.
- **Agents/nodes:** machines that execute builds. Controller orchestrates; agents do work (Docker/Kubernetes agents = ephemeral).
- **Plugins:** Git, Maven, SonarQube Scanner, Docker, Pipeline — Jenkins is plugin-driven.

## Hands-on task

1. Install Jenkins (Docker is fastest):
   ```bash
   docker run -d --name jenkins -p 8080:8080 -p 50000:50000 -v jenkins_home:/var/jenkins_home jenkins/jenkins:lts
   docker logs jenkins     # copy the initial admin password
   ```
   Open `http://localhost:8080`, unlock, install suggested plugins.
2. Create Pipeline job → *Pipeline script from SCM* → your Git repo containing `Jenkinsfile`:
   ```groovy
   pipeline {
       agent any
       stages {
           stage('Checkout') { steps { git branch: 'main', url: 'https://github.com/<you>/<repo>.git' } }
           stage('Build')    { steps { sh 'mvn clean package -DskipTests' } }
           stage('Deploy')   { steps { sh 'cp target/*.war /opt/tomcat/webapps/' } }
       }
       post { failure { echo 'Build failed - check console log' } }
   }
   ```
3. **Build Now**, watch Console Output. Fix errors, re-run.

## Remember

```bash
docker ps                          # is Jenkins up?
docker logs jenkins                # initial password is printed here
# Declarative keywords you must know: pipeline, agent, stages, stage, steps, post, environment, tools
```

## Top interview Q&A

**Q1. What is Jenkins in CI/CD?**
The automation server that triggers builds/tests/deploys on code change, providing a repeatable pipeline with logs, history, and notifications.

**Q2. Declarative vs scripted pipeline?**
Declarative = structured, opinionated, easier syntax (`pipeline/stages/steps`) — recommended. Scripted = flexible Groovy with control flow, harder to maintain.

**Q3. What are stages and why?**
Named steps (Build/Test/Scan/Deploy) that mirror the delivery flow, give visibility, and let you insert quality gates or approvals between them.

**Q4. Build works on your laptop, fails on Jenkins. First checks?**
Different environment: JDK/Maven missing or wrong version (pin with `tools { maven 'Maven3' }`), credentials/env vars not set on controller, network/path differences. Read Console Output bottom-up.

**Q5. How do you secure credentials in Jenkins?**
Store secrets in **Credentials Manager** (username/password, secret text, SSH key) and reference by ID (`withCredentials`) — never hardcode passwords in the Jenkinsfile.

## Self-check

- [ ] Jenkins running; I unlocked it with the initial password
- [ ] A pipeline ran end-to-end from SCM (green build)
- [ ] I can write a declarative Jenkinsfile with 3+ stages
- [ ] I know where secrets belong (Credentials, not code)
