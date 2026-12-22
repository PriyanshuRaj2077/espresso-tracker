# Notes — 01 Minimal Skeleton (Spring Boot 4 + Oracle Free)

- **Related Spec:** [docs/01-minimal-skeleton.md](../docs/01-minimal-skeleton.md) · **Index:** [INDEX.md](./INDEX.md)
- **Last Updated:** 2026-12-22

## 1. Mental Model
- **Why start minimal:** Adding JWT auth, locking, and load tests all at once makes failures impossible to pinpoint. Prove **one request** travels end-to-end (`Windows → Oracle FREEPDB1 → back`) with naive code first — then break it on purpose in Milestone 2.
- **How our local stack connects:**
  - **Windows (`C:` NVMe SSD):** Runs Java 25, Maven, Spring Boot 4, and `k6` load generator.
  - **VirtualBox `oel9.8-flashsale` (`C:` NVMe SSD):** Runs Oracle Linux 9.8 + **Podman** (Oracle's daemonless container tool) hosting `oracle-free` (`:latest-lite`, `FREEPDB1` on port `1521`).
  - **VirtualBox NAT Port Forwarding:**
    - `Windows localhost:1521` → `VM:1521` (Spring Boot JDBC connection)
    - `Windows localhost:2222` → `VM:22` (SSH terminal from Windows PowerShell)

---

## 2. VM, Hypervisor & Storage
- **Why Podman inside VirtualBox instead of Docker Desktop (WSL 2):**
  - *Problem:* Docker Desktop refused to start (`Hypervisor not running`) because Windows `hypervisorlaunchtype` is `off`.
  - *Why:* Enabling Hyper-V/WSL 2 hypervisor can slow down or block VirtualBox VMs used for college.
  - *Fix:* Leave Windows `hypervisorlaunchtype` `off`. Run **Podman** directly inside Oracle Linux 9.8 — same container commands as Docker, zero background daemon, zero conflict with VirtualBox.
- **Thin `.vdi` Disks (`100 GB` vs. `8.4 GB`):**
  - VirtualBox disks are **dynamically allocated** by default. `100 GB` is only the *max ceiling* it is allowed to grow to; real disk usage is only what's written (`8.4 GB`). Always check the `.vdi` file size in Windows before cloning/moving.
- **College VM vs. Project VM Split:**
  - `oel9.8` → **`D:` HDD** (`394 GB` free) — safely isolated for the DBA Bootcamp (Oracle 19c, RMAN backups, and Data Pump dumps grow large).
  - `oel9.8-flashsale` → **`C:` NVMe SSD** (`~11–12 GB` with `:latest-lite`) — Oracle flushes redo logs to disk on every `COMMIT`; an HDD bottlenecks 1,000 req/s `k6` benchmarks on disk waits instead of real locking.
  - *Clone rules:* Choose **Full clone** (100% independent), **Generate new MAC addresses for all network adapters** (avoids network collisions if both VMs ever run together), and leave **Keep Hardware UUIDs** unchecked.
- **RAM Trade-Off (`19.7 GB` total host RAM):**
  - Linux uses extra RAM as a **page cache** to avoid repeatedly reading from disk (big win on HDD). Allocate `~5–6 GB` to the project VM (`~8 GB` on college HDD VM), keeping `8+ GB` free for Windows + IDE + Spring Boot + `k6`. Run **one VM at a time**.
- **Headless VM Boot (No Window, Normal RAM Spike):**
  ```powershell
  & "C:\Program Files\Oracle\VirtualBox\VBoxManage.exe" startvm "oel9.8-flashsale" --type headless  # boot with no GUI window (cloud-server style)
  ```
  - **Why RAM spikes instantly:** `VBoxHeadless.exe` reserves the VM's configured `5000 MB` (~5 GB) on boot — normal and returns immediately on `su -c "poweroff"`.
  - **Peek at screen anytime:** VirtualBox Manager → select VM → **Show** (attaches a window without rebooting).

---

## 3. Linux Networking & Remote Terminal (SSH)
- **`oracle` User vs. `root` (`su -`):**
  - *Problem:* `sudo` failed with `oracle is not in the sudoers file`.
  - *Fix:* Use `su -` (`-` loads `root`'s clean environment) **only** for OS-level commands (`dnf`, `firewall-cmd`, `nmcli`), then `exit` back to `oracle` for everyday work and rootless Podman. *(Linux hides password characters while typing — no `*` or dots.)*
- **Enable Ethernet on Boot (`enp0s3`):**
  - *Problem:* `dnf` couldn't reach Oracle repos; `nmcli device status` *(singular `device`!)* showed `enp0s3` was `disconnected` (common Oracle Linux 9 default).
  - *Fix:*
    ```bash
    nmcli device connect enp0s3                                  # turn on network card now
    nmcli connection modify enp0s3 connection.autoconnect yes    # keep it on after every reboot
    ```
- **Bridged Wi-Fi DHCP Timeout → NAT + Port Forwarding:**
  - *Problem:* `nmcli device connect enp0s3` timed out (`IP configuration could not be reserved`) because many Wi-Fi routers/hotspots block DHCP leases for a VM's virtual MAC address in **Bridged** mode.
  - *Fix:* Switch **only `oel9.8-flashsale`** to **NAT** → **Advanced → Port Forwarding**:
    - `oracle` | `TCP` | Host `127.0.0.1:1521` → Guest `:1521` *(Spring Boot always uses `localhost:1521/FREEPDB1`, even when you change Wi-Fi)*
    - `ssh` | `TCP` | Host `127.0.0.1:2222` → Guest `:22` *(remote terminal access from Windows)*
- **Broken VirtualBox NAT DNS (`10.0.2.2`):**
  - *Problem:* `dnf` still failed with `Could not resolve host: yum.oracle.com` even after NAT connected.
  - *How to diagnose (always split in 2 layers):*
    1. `ping -c 2 8.8.8.8` → succeeded (`0%` loss), proving **raw internet works**.
    2. `cat /etc/resolv.conf` → showed `nameserver 10.0.2.2` (VirtualBox's broken DNS proxy).
  - *Fix (switch to Google + Cloudflare DNS permanently):*
    ```bash
    nmcli connection modify enp0s3 ipv4.dns "8.8.8.8 1.1.1.1" ipv4.ignore-auto-dns yes
    nmcli connection up enp0s3
    ```
- **Windows PowerShell → VM Terminal (SSH for Copy-Paste):**
  - *Problem:* Copy-pasting multi-line commands into VirtualBox's console didn't work.
  - *Fix:* Open **Windows PowerShell** (not the VM window) and run:
    ```powershell
    ssh -p 2222 oracle@localhost
    ```
    Type `yes` once to trust the host key, enter `oracle`'s password, and control the VM like a real remote Linux server with full copy-paste (`Ctrl+V` / Right-Click).

---

## 4. Oracle Free & Podman Setup
- **Install Podman & Open Port `1521` (as `root`):**
  ```bash
  dnf install -y container-tools               # installs Podman + helpers (-y skips yes/no prompt)
  firewall-cmd --permanent --add-port=1521/tcp # saves rule to survive reboots (NOT active yet!)
  firewall-cmd --reload                        # activates the saved rule immediately
  ```
- **Pull Image & Create Persistent Volume (as `oracle`):**
  ```bash
  podman pull --retry 5 container-registry.oracle.com/database/free:latest-lite  # ~800 MB download; retries on Wi-Fi drops
  podman volume create OracleDBData                                              # survives container restarts/deletes
  ```
  - **Why pull first with `--retry 5`:** Flaky Wi-Fi causes `unexpected EOF` mid-layer during `podman run`; pulling first retries cleanly while keeping finished blobs cached.
  - **Start command (single line avoids SSH paste truncation):**
    ```bash
    podman run -d --name oracle-free -p 1521:1521 -e ORACLE_PWD="Oracle123" -v OracleDBData:/opt/oracle/oradata:Z container-registry.oracle.com/database/free:latest-lite
    ```
    - `-d` → detached (runs in background so prompt stays free)
    - `--name oracle-free` → friendly handle for `podman start` / `stop` / `logs -f oracle-free`
    - `-p 1521:1521` → container port `1521` → VM port `1521` (already forwarded to Windows `localhost:1521`)
    - `-e ORACLE_PWD=...` → sets admin password for `SYS`, `SYSTEM`, and `PDBADMIN`
    - `-v OracleDBData:/opt/oracle/oradata:Z` → persistent volume + SELinux label so Oracle Linux 9 lets the container write files
  - **Check readiness & daily control:** `podman logs -f oracle-free` (wait for `DATABASE IS READY TO USE!`, then `Ctrl+C`). Tomorrow use **`podman start oracle-free`** (NOT `run` — container & data persist); shut down cleanly with `podman stop oracle-free` before `su -c "poweroff"`.
  - **`ORACLE_PWD` rule:** Must include uppercase + lowercase + digit (avoid `@` / `:`).
  - **Why `:latest-lite`:** Skips DBA tools like RMAN/Data Pump (~10 GB full image) while keeping full SQL, locking, transactions, and `FREEPDB1`.
  - **Why `:Z` on volume mounts:** `-v OracleDBData:/opt/oracle/oradata:Z` sets the SELinux label so Oracle Linux 9 allows the container to write datafiles.
- **Create `USERS` Tablespace & `flashsale` User (26ai `:latest-lite` Gotcha):**
  - *Problem:* `CREATE USER flashsale ... DEFAULT TABLESPACE USERS` failed with `ORA-00959: tablespace 'USERS' does not exist`.
  - *Why:* `Oracle 26ai Free :latest-lite` (`23.26.4.0.0`) only ships `SYSTEM`, `SYSAUX`, `UNDOTBS1`, and `TEMP` inside `FREEPDB1` — never store app tables in `SYSTEM`/`SYSAUX`.
  - *Fix (as `system@localhost:1521/FREEPDB1`):*
    ```sql
    CREATE TABLESPACE USERS DATAFILE '/opt/oracle/oradata/FREE/FREEPDB1/users01.dbf' SIZE 50M AUTOEXTEND ON NEXT 50M MAXSIZE 2G;
    ALTER DATABASE DEFAULT TABLESPACE USERS;
    CREATE USER flashsale IDENTIFIED BY "FlashSale123" DEFAULT TABLESPACE USERS TEMPORARY TABLESPACE TEMP;
    GRANT CONNECT, RESOURCE TO flashsale;
    ALTER USER flashsale QUOTA UNLIMITED ON USERS;  # verify via user_ts_quotas / dba_ts_quotas (max_bytes = -1 means unlimited)
    ```
  - **Why `CREATE TABLE` succeeds without `QUOTA` but `INSERT` fails (`ORA-01950`):** Oracle uses **deferred segment creation** — `CREATE TABLE` only writes metadata (0 bytes allocated). The first `INSERT` claims the first physical extent in `USERS`, checks quota, and crashes if 0 bytes are allowed. Quotas exist so one buggy app can't fill the whole shared tablespace.

---

## 5. Quick Recall Bullets
- **Debug `Could not resolve host` in 2 steps:** Test `ping 8.8.8.8` first — if IP replies, routing works and the fault is DNS (`/etc/resolv.conf`).
- **Thin vs. pre-allocated `.vdi`:** Virtual max size (`100 GB`) ≠ actual disk usage (`8.4 GB`).
- **NAT + Port Forwarding vs. Bridged:** Bridged breaks often on Wi-Fi routers; NAT forwarding works anywhere and keeps JDBC fixed at `localhost:1521`.
- **`firewall-cmd` two-step rule:** `--permanent` writes to disk; `--reload` applies it live.
- **Rootless Podman:** Runs containers as a normal user (`oracle`) with no root daemon — safer blast radius on ports `> 1024`.
