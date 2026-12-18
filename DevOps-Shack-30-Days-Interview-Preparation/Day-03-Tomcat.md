# Day 3: Apache Tomcat

**Goal:** Explain what a servlet container is and deploy a `.war` app to Tomcat manually and via Jenkins later.

## Learn (brief)

- **Tomcat** = open-source **Java servlet container + web server** from Apache. It runs Java web apps packaged as **WAR** (Web Application Archive) files and serves HTTP on **port 8080** by default.
- It implements Servlet/JSP specs — your Spring/servlet app alone cannot serve HTTP until deployed into a container like Tomcat.
- **Key folders:** `bin/` (startup scripts), `conf/` (`server.xml` = port config, `tomcat-users.xml` = users), `webapps/` (drop WAR here — folder name = URL path), `logs/` (`catalina.out`).
- **Deploy = copy WAR to `webapps/`** and Tomcat auto-deploys it. Undeploy = delete the WAR + expanded folder.

## Hands-on task

```bash
# Install (Ubuntu/Debian sample) and start:
sudo apt install -y tomcat10        # package name varies by distro (tomcat9/tomcat10)
sudo systemctl start tomcat10       # or directly: $CATALINA_HOME/bin/startup.sh
sudo systemctl enable tomcat10

# Deploy an app built yesterday:
cp target/myapp.war /var/lib/tomcat10/webapps/     # path varies; check your install
# or: $CATALINA_HOME/webapps/

tail -f /var/log/tomcat10/catalina.out             # watch deployment logs
curl http://localhost:8080/myapp/                  # app must respond
```

If port 8080 is blocked, open it in your VM NSG/security group (just like port 80 in earlier Azure lab).

## Remember

```bash
$CATALINA_HOME/bin/startup.sh     # manual start (no systemd)
$CATALINA_HOME/bin/shutdown.sh    # manual stop
# default URL: http://server:8080/<war-name-without-.war>/
```

## Top interview Q&A

**Q1. Tomcat vs Apache HTTP Server?**
Apache httpd serves static files (HTML/images) and can proxy; Tomcat is a **Java servlet container** that executes servlets/JSP and serves dynamic Java apps. Often used together (Tomcat behind Apache), or Tomcat standalone.

**Q2. WAR vs JAR?**
JAR = library/executable archive. WAR = web app archive (classes + `WEB-INF` + web resources) meant to deploy into a servlet container.

**Q3. How do you deploy an app to Tomcat in a pipeline?**
Build WAR with Maven → copy/upload WAR to `webapps/` (SCP, Ansible, or Tomcat Manager app) → Tomcat auto-deploys → verify with curl on 8080.

**Q4. Tomcat didn't pick up my app — why?**
Wrong `webapps` folder, WAR failed to compile/start (check `catalina.out` for exceptions), or a stale exploded folder from a previous deploy shadowing the new WAR — delete both and redeploy.

**Q5. Default port? How to change it?**
8080. Edit `<Connector port="8080">` in `conf/server.xml`, restart Tomcat.

## Self-check

- [ ] I can explain servlet container vs static web server
- [ ] I deployed a WAR by copying to `webapps/` and opened it on :8080
- [ ] I know where logs/config live (`catalina.out`, `server.xml`)
- [ ] I can start/stop Tomcat both ways (systemctl and bin scripts)
