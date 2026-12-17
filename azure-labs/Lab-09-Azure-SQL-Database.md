# Lab 9: Deploy Azure SQL Database, Create a Database & Table

> **Objective:** Provision an Azure SQL **logical server + database (Basic tier)**, allow your IP through the firewall, connect with the portal **Query editor**, and create/query a `Students` table.
> **Level:** Beginner · **Time:** ~30 minutes

## Before you start

- Azure subscription + portal (SQL DB Contributor), basic SQL
- **Globally-unique server name**, e.g. `lab-sql-server4821` (append digits if taken)
- A strong SQL admin password (≥8 chars with upper, lower, number, symbol — you'll reuse it in the Query editor; example pattern: `Lab@12345` is *not* strong enough for a real server, use your own)
- Names used:

| Item | Value |
|---|---|
| Resource group | `sql-lab-rg` |
| Logical server | `lab-sql-server<unique>` (SQL auth, login `sqladmin`) |
| Database | `labdb` — **Basic tier (DTU 5)**, backup storage **Locally-redundant** (cheapest) |
| Table | `Students (StudentID, StudentName, Course, EnrollDate)` |

**Key concept:** The logical server is the entry door (globally unique DNS name, firewall lives here). The database sits inside it. No firewall entry for your IP = connection refused, even with the right password.

---

## Steps

### Step 1: Resource group
Portal → open `sql-lab-rg` (create in e.g. **Central India** if missing).

### Step 2–5: Start the SQL Database wizard, create server + pick cheapest tier
1. Search **SQL databases → Create**.
2. **Basics:**
   - Resource group `sql-lab-rg` · Database name `labdb` · Region same as RG
   - Workload environment: **Development**
   - **Compute + storage: click "Configure database"** → select **Basic** tier (DTU-based, 5 DTUs) → **Apply**. ⚠️ Don't accept the default General Purpose tier — it costs far more for a lab.
   - **Do NOT** select the AdventureWorks sample database (we need an empty DB for our table).
3. **Server:** click **Create new**:
   - Server name: `lab-sql-server4821` (globally unique, lowercase + digits/hyphens)
   - Server admin login: `sqladmin` · Password: your strong password (note it!) → **OK**

### Step 6: Backup redundancy (cheapest)
**Backup** tab → Backup storage redundancy: **Locally-redundant** → Next.
(It's on the Configure-database page: "Backup storage redundancy" — pick Locally-redundant, not Zone-redundant/Geo-redundant.)

### Step 7: Networking
**Networking** tab:
- Connectivity method: **Public endpoint**
- Firewall rules: **Add current IP** (adds your home/office IP)
- Tick **Allow Azure services and resources to access this server** (helps portal Query editor)
- **Review + create → Create**. Deployment takes a few minutes.
- ✅ Server + database `labdb` deployed; status **Online**.

### Step 8: Review firewall rules
Server `lab-sql-server...` → **Networking**: your client IP rule is listed. (Home broadband IPs change — if you later get "cannot connect", just re-add the new IP here.)

### Step 9: Open Query editor
1. Open database `labdb` → left menu **Query editor (preview)**.
2. Login: **SQL authentication**, user `sqladmin`, your password → **OK**.
   - ✅ Empty query pane opens (connected through the firewall).

### Steps 10–13: Create table, insert & query (run each block, click **Run**)

```sql
CREATE TABLE Students (
    StudentID   INT PRIMARY KEY,
    StudentName NVARCHAR(100) NOT NULL,
    Course      NVARCHAR(100) NOT NULL,
    EnrollDate  DATE          NOT NULL
);
```
✅ "Commands completed successfully."

```sql
INSERT INTO Students (StudentID, StudentName, Course, EnrollDate) VALUES
(1, 'Amit Sharma',  'Cloud Computing', '2026-01-10'),
(2, 'Priya Patil',  'Cloud Computing', '2026-01-15'),
(3, 'Rahul Verma',  'Data Science',    '2026-01-20');
```
✅ "3 rows affected."

```sql
SELECT StudentID, StudentName, Course, EnrollDate
FROM Students
ORDER BY EnrollDate;
```
✅ Results pane shows all **3** rows.

Filtered query (expected: only the 2 Cloud Computing students, by date):
```sql
SELECT StudentID, StudentName, Course, EnrollDate
FROM Students
WHERE Course = 'Cloud Computing'
ORDER BY EnrollDate;
```

### Step 14: Verify in Object explorer
Query editor → **Object Explorer** (left pane) → refresh icon → expand `labdb → Tables` → `Students` with its 4 columns. ✅

---

## Verification checklist

- [ ] Logical server created (unique name), SQL auth login `sqladmin`
- [ ] `labdb` Online on **Basic** tier, Locally-redundant backup
- [ ] Your client IP in firewall rules; Query editor connects
- [ ] `Students` table created, 3 rows inserted, SELECT returns them (filtered query = 2 rows)

**Lab PASS when:** database is Online and `Students` returns the inserted rows.

## Common errors & fixes

| Error | Fix |
|---|---|
| Query editor: cannot connect / timeout | Your IP isn't allowed — Server → Networking → **Add current IP** → Save, then reconnect. |
| "Login failed for user 'sqladmin'" | Wrong password, or SQL auth wasn't enabled. Re-check credentials used at server creation. |
| "Server name is not available" | Globally unique — append random characters and retry (update the name everywhere). |
| Worked yesterday, blocked today | Dynamic home IP changed — re-add current IP rule. |
| Bill higher than expected | You picked General Purpose. Recreate/confirm **Basic (5 DTU)** tier. |

## Cleanup

Drop table if keeping the DB: `DROP TABLE Students;` — then delete database → logical server, or just the whole thing:
`az group delete --name sql-lab-rg --yes --no-wait` (Basic tier is cheap, but SQL servers still bill while they exist — delete when done).
