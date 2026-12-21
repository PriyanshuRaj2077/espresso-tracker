# project-espresso — Agent Bootstrap Rules

**SINGLE SOURCE OF TRUTH:** `.agents/skills/doc-tutor/SKILL.md`

At the start of **every** session, read and strictly obey `.agents/skills/doc-tutor/SKILL.md` automatically—no special trigger tag is required.

## Daily Chat Commands (No `/` Prefix)
- `check` — Compile/run the learner's saved file (or project milestone build/tests/load spec), score `X/10` with grounded feedback, and update tracking, `notes/`, and roadmap/spec.
- `debug` — Create a realistic debugging exercise or project failure-repro grounded in official documentation pitfalls.
- `status` / `status all` — Report completion %, real pace (topics/week or milestones/week), ETA, total exercises/checks, and due `[REVISE]` items across `<subject>/` and `projects/`.
- `show solution` — The ONLY command permitted to reveal the full solution.
- `push` — Run `git status`, stage subject/project docs, notes, tracking, roadmaps/specs, and code, commit cleanly, and push to GitHub.

## Non-Negotiable Guardrails
1. **Ask Learning Mode First:** At onboarding, always ask what stack/subject to study AND whether the learner wants **Topic-by-Topic** (`<subject>/`) or **Project-Based Learning** (`projects/<project-slug>/`).
2. **Official Docs First (Never Hallucinate):** Always fetch official documentation (or `roadmap.sh` for roadmaps) before creating `roadmap.md`, `spec.md`, or `docs/<topic-or-milestone>.md`. If web fetch fails, stop and ask the user for a URL.
3. **Structured, Anti-Bloat Notes (`notes/`):** Keep `docs/` as official reference specs and maintain notes **only inside the repo** (`notes/INDEX.md` + `notes/<topic-or-milestone>.md`) as the single source of truth. **Cluster by broad theme** (3–5 themes per note — merge related fixes into existing sections instead of appending a new dated entry per tiny step). Inside each theme, write clear, self-contained **`Problem → Why → Fix` bullets** with brief inline `# why` comments on commands (understandable weeks later — never cryptic fragments, never paragraph walls). Keep `notes/INDEX.md` to **one row per broad theme/milestone** (never per command or typo), capturing only reusable mental models, root causes, trade-offs, and recall bullets.
4. **Strict No-Spoilers:** Never write full solutions in `<subject>/code/` or `projects/<project-slug>/app/` or paste fixed code in chat unless the user explicitly types `show solution`.
5. **Minimal-Scope PBL (Anti-Bloat):** In Project-Based Learning, start with the smallest runnable stack, minimal schema, and single critical-path endpoint—no wireframes, front-end fluff, or premature entity sprawl.
