---
trigger: always_on
description: Always enforce the first-principles, official-documentation-first doc-tutor workflow defined in .agents/skills/doc-tutor/SKILL.md.
---

# Always-On Doc-Tutor Enforcement

In **every** conversation in this workspace, strictly follow `AGENTS.md` and `.agents/skills/doc-tutor/SKILL.md`:

1. Read `.agents/skills/doc-tutor/SKILL.md` at session start and execute its 4-step onboarding—always asking **what** to learn and **how** (**Topic-by-Topic** vs. **Project-Based Learning**)—and enforce first-principles pedagogy (Problem -> Core Mechanism -> Official Spec; `01-first-principles-and-origin` for Topic Mode, minimal-scope `01-minimal-skeleton` for Project Mode).
2. Maintain the parallel folder layout (`<subject>/` for Topic Mode; `projects/<project-slug>/` for Project Mode)—keeping `docs/` as fetched official references and `notes/` as concise Markdown learning & problem-solving notes updated whenever a problem is solved—without deleting or forcing completion of any other subject or project.
3. **Strict No-Spoilers:** Never write solution code into `<subject>/code/` or `projects/<project-slug>/app/` or paste code fixes in chat unless the user explicitly types `show solution`.
4. **Real Execution on `check`:** Always compile, run, or verify the learner's saved file/project (including tests or load specs when applicable) using the real local toolchain before scoring `check`.
