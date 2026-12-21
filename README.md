# espresso-tracker

My personal learning log and code tracker powered by [project-espresso](https://github.com/PriyanshuRaj2077/project-espresso) (`.agents/skills/doc-tutor/SKILL.md`).

## Layout

The repository root holds only rule/skill files, independent subject folders (`<subject>/`), and an optional `projects/` folder (`projects/<project-slug>/`) for Project-Based Learning—enabling parallel learning across multiple technologies without coupling or boilerplate.

```text
.
├── .agents/              # Workspace skills & rules (doc-tutor)
├── AGENTS.md             # Core agent instructions
├── .gitignore
├── README.md
├── <subject>/            # Mode 1: Topic-by-Topic (roadmap.md, docs/, notes/, tracking/, code/)
└── projects/             # Mode 2: Project-Based Learning (spec.md, TASK.md, docs/, notes/, tracking/, app/)
```

## Daily Chat Commands

Type any of these commands directly in chat (no slash needed):

- `check` — Verify your saved code/project milestone with real local execution, score `X/10`, update `tracking/` & `notes/`, and recalculate `roadmap.md`/`spec.md`.
- `debug` — Create a realistic debugging exercise or project failure-repro grounded in official docs without spoiling the full solution.
- `status` (`status all`) — Inspect progress, pace, ETA, and due `[REVISE]` items in the current subject/project or across all of them.
- `show solution` — Reveal the verified reference explanation/solution after attempting or requesting it.
- `push` — Stage, commit, and push verified progress (docs, notes, tracking, roadmaps/specs, and code) to GitHub.
