# Day 16: Ansible (Configuration Management)

**Goal:** Configure remote servers idempotently with ad-hoc commands, then a playbook (install Nginx + deploy a page), using inventory and variables.

## Learn (brief)

- **Ansible** = agentless automation over **SSH** (Linux) / WinRM (Windows). You describe *desired state* in YAML **playbooks**; modules converge servers to it. Re-running = no changes (idempotent).
- **Inventory** = hosts file (groups like `[webservers]`).
- **Play** = tasks on a host group. **Task** = one module call (`apt`, `copy`, `service`, `template`...). **Handlers** = run-on-change (e.g. restart nginx when config changes). **Roles** = reusable, structured bundles (tasks/handlers/vars/templates).
- **Facts** = auto-gathered host info (`ansible_os_family` etc.) — use in `when:` conditions.
- **Vault** = encrypted variables/secrets (`ansible-vault`).

## Hands-on task

```bash
pip install ansible-core          # or: sudo apt install ansible
ssh-copy-id azureuser@<SERVER_IP> # key-based SSH (no password prompts)

cat > inventory.ini <<'EOF'
[webservers]
<SERVER_IP> ansible_user=azureuser
EOF

ansible -i inventory.ini webservers -m ping        # ad-hoc test: pong?
ansible -i inventory.ini webservers -a "uptime"     # ad-hoc command module

cat > playbook.yml <<'EOF'
- hosts: webservers
  become: true
  vars: { page_title: "Configured by Ansible" }
  tasks:
    - name: Install nginx
      apt: { name: nginx, state: present, update_cache: true }
    - name: Deploy page
      copy:
        dest: /var/www/html/index.html
        content: "<h1>{{ page_title }}</h1>\n"
    - name: Ensure nginx running
      service: { name: nginx, state: started, enabled: true }
EOF

ansible-playbook -i inventory.ini playbook.yml      # convergent run
ansible-playbook -i inventory.ini playbook.yml      # 2nd run: changed=0 (idempotent proof)
curl http://<SERVER_IP>                             # page shows title?
ansible-vault encrypt_string --name db_password 'S3cret!' --output vault.yml   # secrets pattern (uses editor)
```

## Remember

```bash
ansible-playbook -i inventory.ini playbook.yml --check --diff   # dry-run with previews
ansible-playbook -i inventory.ini playbook.yml --limit webservers
# verbose: -v / -vvv when a task fails
```

## Top interview Q&A

**Q1. Ansible vs Terraform?**
Ansible = config management (in-place convergence of existing servers, agentless SSH). Terraform = provisioning (creates cloud resources via APIs, stateful). Often combined: Terraform creates, Ansible configures (Days 17–19).

**Q2. What is idempotency and why do modules aim for it?**
Applying the same playbook repeatedly converges to the same state with no unintended changes — safe re-runs, predictable automation. Modules check current state before acting.

**Q3. Play vs task vs role?**
Play = tasks applied to a host group. Task = single module action. Role = packaged, reusable collection (tasks/handlers/vars/templates) referenced by name.

**Q4. How are secrets handled?**
Ansible Vault (`ansible-vault encrypt`, `vault_password_file` in CI) — never plaintext in Git. In pipelines inject vault password from secret store.

**Q5. Handler example?**
`notify: Restart nginx` on a template task; handler runs once at play end **only if** the task reported a change. Prevents restart-per-file.

## Self-check

- [ ] Ad-hoc `ping`/`uptime` worked over SSH inventory
- [ ] Playbook installed nginx and deployed a page; second run showed `changed=0`
- [ ] I used a variable + a handler (or can explain both)
- [ ] I know Vault basics for secrets
