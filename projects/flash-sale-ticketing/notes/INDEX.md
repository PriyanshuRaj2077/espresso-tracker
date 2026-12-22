# Revision Index — Flash-Sale Ticketing Engine

> **Smart Notes Rule:** One row per **broad theme** (never per tiny command or typo). Details live inside each milestone note, clustered into 3–5 sections. Single source of truth inside this repo.

---

## Milestone 01 — Minimal Skeleton
**Note:** [01-minimal-skeleton.md](./01-minimal-skeleton.md)

| Theme | What's Inside (One-Line Brief) |
| --- | --- |
| [Mental Model](./01-minimal-skeleton.md#1-mental-model) | End-to-end architecture: Windows (`Java 25`, `Spring Boot 4`, `k6`) ↔ VirtualBox NAT ↔ Oracle Free in Podman. |
| [VM, Hypervisor & Storage](./01-minimal-skeleton.md#2-vm-hypervisor--storage) | Why Podman > Docker Desktop (Hyper-V conflict), thin `.vdi`, `C:` SSD vs `D:` HDD split, clone MAC/UUID, RAM & headless boot. |
| [Linux Networking & SSH](./01-minimal-skeleton.md#3-linux-networking--remote-terminal-ssh) | `su -` least privilege, `enp0s3` autoconnect, Bridged Wi-Fi → NAT forwarding (`1521`/`2222`), DNS `10.0.2.2` fix, PowerShell `ssh -p 2222`. |
| [Oracle Free & Podman](./01-minimal-skeleton.md#4-oracle-free--podman-setup) | `container-tools`, `firewall-cmd`, `pull --retry 5`, `podman run` flags, `:latest-lite` `:Z`, and 26ai `USERS` tablespace + `flashsale` user. |
| [Quick Recall Bullets](./01-minimal-skeleton.md#5-quick-recall-bullets) | 5 crisp one-liners for fast revision and interviews. |

---

## Upcoming Milestones
- *02 — Reproduce Overselling*
- *03 — Oracle Locking & Isolation*
- *04 — Stateless JWT Auth*
- *05 — Pool Tuning & Load Proof*
- *06 — Idempotency & Hardening*
