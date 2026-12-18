# Foundation: Linux Interview Quick Revision

> Interviewers test Linux first, every time. Work through this in ~1 hour alongside Day 1–2. Commands are the ones that actually appear in interviews and on-call.

## Files & navigation
```text
pwd  ls -la  cd  mkdir -p a/b/c  cp  mv  rm -rf (careful!)  touch
find /var/log -name "*.log" -mtime -1     # modified in last 24h (classic question)
find . -type f -size +100M                # big files
du -sh .                                  # folder size;  df -h = filesystem free
```

## Viewing & searching text
```bash
cat, less, head, tail -n 50, tail -f app.log        # -f = follow live
grep -i "error" app.log                              # -i case-insensitive
grep -rn "TODO" src/                                 # recursive + line numbers
grep -E "error|warn" app.log                         # alternation
sed -n '10,20p' file.log                             # lines 10-20
awk '{print $1}' access.log                          # first field (IPs etc.)
wc -l file                                           # line count
```

## Permissions & ownership
```bash
ls -l                # -rw-r--r-- / drwxr-xr-x  (owner/group/other × rwx)
chmod 755 script.sh  # rwxr-xr-x (executable for all, writable by owner)
chmod +x script.sh
chmod 600 ~/.ssh/id_rsa   # private key must be 600 or ssh rejects it
chown user:group file
sudo usermod -aG sudo user_name      # add user to a group
id                                   # who am I + my groups
```

## Processes & services
```bash
ps aux | grep nginx
top / htop                           # live CPU/mem (q to quit)
systemctl status nginx               # systemd: status/start/stop/enable (boot)
journalctl -u nginx -f               # service logs
kill <pid>  /  kill -9 <pid>         # TERM then KILL (9 = force, last resort)
```

## Disk, memory, CPU checks (the "server is slow" trio)
```bash
df -h        # disk full?
free -h      # memory/swap?
uptime       # load averages: 1/5/15 min vs cpu count
lsblk        # block devices (Day 6 disk lab!)
```

## Networking essentials
```bash
ip a / ip addr                       # interfaces + IPs (ifconfig is legacy)
ss -tlnp                             # listening ports (netstat -tuln old equivalent)
ping -c4 host                        # reachability (ICMP)
curl -I http://host:8080/path        # HTTP headers test
nc -vz host 22                       # TCP port open?
nslookup domain / dig domain A       # DNS (Day: lookup A/AAAA/MX/NS/CNAME)
hostname -I                          # this machine's IPs
```

## Users, archives, shell basics
```bash
adduser devuser; sudo usermod -aG sudo devuser; passwd devuser
tar -czf backup.tar.gz folder/       # create gz archive
tar -xzf backup.tar.gz               # extract
zip -r app.zip folder/  /  unzip app.zip
echo $HOME; export MYVAR=value       # env vars (persist via ~/.bashrc)
history | grep ssh                   # recall commands
```

## Top Linux interview Q&A (rapid-fire)

1. **Absolute vs relative path?** Absolute starts at `/` (works from anywhere); relative is from current dir.
2. **Disk space?** `df -h` (filesystems), `du -sh <dir>` (one folder).
3. **Symlink?** `ln -s target link_name` — a shortcut file pointing to a path; `-L` follows to real target.
4. **Files modified last 24 hours?** `find dir -mtime -1` (or `-mmin -1440`).
5. **chmod 755 means?** Owner rwx, group rx, others rx.
6. **TCP vs UDP?** TCP = reliable, ordered, connection-oriented (HTTP/SSH). UDP = fast, unreliable, connectionless (DNS, streaming).
7. **`tail -f` vs `tail`?** `-f` follows new lines live — the #1 on-call command.
8. **Process vs thread?** Process = independent program instance (own memory). Thread = execution unit *inside* a process sharing memory.
9. **Where are service logs?** App logs vary; systemd services → `journalctl -u <service>`; nginx → `/var/log/nginx/`.
10. **`ps` vs `top`?** `ps` = snapshot list; `top/htop` = live updating view.

## Self-check
- [ ] I can do the slow-server trio (`df -h`, `free -h`, `uptime`) blindfolded
- [ ] grep/tail/find combos are muscle memory
- [ ] I can explain permissions numbers (755/644/600) instantly
- [ ] I know `ss`, `curl -I`, `dig` for network checks
