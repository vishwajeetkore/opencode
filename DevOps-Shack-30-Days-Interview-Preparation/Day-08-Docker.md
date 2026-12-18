# Day 8: Docker (Containers)

**Goal:** Build an image from a Dockerfile, run it, manage containers/volumes, and use Docker Compose for a multi-container app.

## Learn (brief)

- **Container ≠ VM:** containers share the host kernel and start in seconds; VMs virtualise hardware and boot a full guest OS. Images are layered, immutable templates; a running image instance is a container.
- **Dockerfile** = recipe (`FROM`, `COPY`, `RUN`, `EXPOSE`, `CMD`/`ENTRYPOINT`…). Each instruction = one cached layer — order matters (copy `pom.xml` + install deps *before* copying source to reuse cache).
- **Registry:** Docker Hub / ACR (Day 14). Images are tagged `name:tag` (never rely on implicit `latest` in prod).
- **CMD vs ENTRYPOINT:** CMD = default command (overridable at run). ENTRYPOINT = fixed executable; CMD supplies default args. Interview favourite.
- **Volumes** persist data outside container lifecycle; bind mounts map a host folder in.

## Hands-on task

```bash
# 1) Dockerfile for a tiny app (or use nginx):
#    FROM nginx:alpine
#    COPY index.html /usr/share/nginx/html/index.html
#    EXPOSE 80

docker build -t myweb:1.0 .                 # build (use the layer cache on rebuilds)
docker images                               # see myweb:1.0
docker run -d --name web -p 8080:80 myweb:1.0
curl http://localhost:8080                  # your page?
docker logs web                             # container logs
docker exec -it web sh                      # shell inside (alpine has sh; ubuntu imgs have bash)
docker stop web && docker rm web

# 2) Push/pull with a registry account (Docker Hub sample):
docker login
docker tag myweb:1.0 <youruser>/myweb:1.0
docker push <youruser>/myweb:1.0
```

Compose version (app + db):
```yaml
services:
  web:
    build: .
    ports: ["8080:80"]
    depends_on: [db]
  db:
    image: mysql:8
    environment: { MYSQL_ROOT_PASSWORD: example }
    volumes: ["dbdata:/var/lib/mysql"]
volumes: { dbdata: {} }
```
```bash
docker compose up -d     # build+start all (modern CLI; older: docker-compose)
docker compose ps && docker compose down      # add -v to drop volumes too
```

## Remember

```bash
docker ps -a            # all containers incl. stopped
docker image ls         # images
docker system prune     # clean dangling images/containers (careful!)
# inspect networking:
docker network ls
docker network inspect bridge
```

## Top interview Q&A

**Q1. Image vs container?**
Image = immutable snapshot/template (layers). Container = running instance of an image with a writable layer on top; stopped/removed containers lose writable-layer changes unless volume-mounted.

**Q2. Container vs virtual machine?**
Containers virtualise the OS (share kernel, light, fast). VMs virtualise hardware (full OS, heavier, stronger isolation). Kubernetes (Day 10) orchestrates containers.

**Q3. CMD vs ENTRYPOINT?**
ENTRYPOINT sets the main executable (hard to override); CMD provides default arguments that `docker run image <args>` overrides. Common pattern: `ENTRYPOINT ["java","-jar"]` + `CMD ["app.jar"]`.

**Q4. Layer caching — how do you speed builds?**
Order Dockerfile from least- to most-changing: base → deps (pom/package files + install) → source copy → build. A changed layer invalidates it and everything after.

**Q5. Data persistence options?**
Named volumes (Docker-managed, backup-friendly), bind mounts (host path, dev convenience), tmpfs (memory-only). Production DBs use volumes — never rely on container writable layer.

## Self-check

- [ ] I built an image and ran it; page served on mapped port
- [ ] I used logs/exec to debug a running container
- [ ] Compose brought up web+db together and `down` cleaned up
- [ ] I can explain CMD vs ENTRYPOINT and layer caching out loud
