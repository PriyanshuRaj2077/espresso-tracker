# Oracle Database Administration Bootcamp — Syllabus

**Program:** Oracle Database Administration Bootcamp  
**Conducted by:** Oracle in collaboration with LNCT Group, Bhopal  
**Duration:** 5 Months · 100 Training Hours · ~20 Saturdays · 5 Hours / Session

---

## Complete Month-Wise Syllabus

### Month 1 – Linux and Database Fundamentals
- Linux installation and commands
- SQL fundamentals
- PL/SQL introduction
- Database objects

**What you'll learn:** How to work with Linux and interact with databases using SQL.

### Month 2 – Oracle Database Architecture
- Oracle Database 19c installation
- Oracle database architecture
- Backup and recovery fundamentals
- RAC (Real Application Clusters)
- ASM (Automatic Storage Management)
- Data Guard Broker

**What you'll learn:** How enterprise Oracle databases are structured and maintained.

### Month 3 – Database Administration
- RMAN (Recovery Manager)
- Data Pump
- Performance monitoring
- SQL query tuning
- Database migration
- GoldenGate overview

**What you'll learn:** How database administrators maintain, optimize, back up, and migrate databases.

### Month 4 – Enterprise Tools and Cloud
- Oracle Enterprise Manager (OEM)
- Release management
- Database patching
- Oracle Support
- ServiceNow / JIRA
- OCI (Oracle Cloud Infrastructure)
- Exadata overview

**What you'll learn:** How database infrastructure is managed in enterprise environments.

### Month 5 – Certification and Career Preparation
- OCI free certification opportunities
- Interview preparation
- Resume preparation
- Placement readiness

---

## Technologies You'll Encounter

- Linux (Oracle Linux 9.8)
- SQL & PL/SQL
- Oracle Database 19c
- RMAN (Recovery Manager)
- RAC (Real Application Clusters)
- ASM (Automatic Storage Management)
- Data Guard
- GoldenGate
- OCI (Oracle Cloud Infrastructure)
- Exadata
- OEM (Oracle Enterprise Manager)

---

## Local VM & Storage Notes

- **Why the bootcamp needs ~100 GB headroom:** Month 2–3 cover full **Oracle 19c installation**, **RMAN backups**, **Data Pump**, archive logs, and patching — which can easily grow far past the free space on `C:` (~78 GB free).
- **Recommended VM Split (VirtualBox):**
  - **`oel9.8` (College Bootcamp VM)** → Move to **`D:\VirtualBox VMs`** (`394 GB` free HDD) so Oracle 19c / RMAN / Data Pump labs never run out of space.
  - **`oel9.8-flashsale` (Project Clone)** → Keep on **`C:`** (`NVMe SSD`, ~11–12 GB total with Oracle Free `:latest-lite`) for fast Spring Boot + `k6` load tests.
- **Keep Windows `hypervisorlaunchtype` untouched (`off`)** so VirtualBox runs at full native speed.

---

## Assessment & Focus Notes

- This is primarily a **Database Administration (DBA) & enterprise infrastructure** program rather than a general software development bootcamp.
- **Highest-leverage overlap for Java / Spring Boot backend roles:** SQL, PL/SQL, Linux, Oracle architecture, SQL query tuning, and performance monitoring.
- **Note on certifications:** Mentioning "OCI free certification opportunities" does not automatically guarantee a free exam voucher or completion certificate — verify current Oracle promo terms directly.
- **Learning rule:** Focus on *how Oracle works internally* (redo/undo logs, locking, MVCC, failure recovery, query plans, HA) rather than memorizing commands.
