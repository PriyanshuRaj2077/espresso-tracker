# Notes — First Principles and Origin of Java

- **Related Spec:** [docs/01-first-principles-and-origin.md](../docs/01-first-principles-and-origin.md)
- **Last Updated:** 2026-12-21

## 1. Mental Model (In Plain Words)
- **Core problem:** Native-compiled binaries (like C/C++) tie code to one OS/CPU and leave memory safety (`malloc`/`free`) to the programmer.
- **How it works:**
  - `javac` compiles `.java` source into platform-independent bytecode (`.class`).
  - The JVM loads, verifies, and runs bytecode via an Interpreter + JIT compiler (hot paths become native machine code).
  - Per-thread execution state lives on the JVM Stack (`pc` + Frames); objects/arrays live on the shared Heap managed by the Garbage Collector.

## 2. Problems Solved Log

_No scored checks logged yet — entries will be appended automatically after each `check`._

## 3. Trade-Offs & Pitfalls to Remember
- **Stack vs. Heap:** Local variables inside a method frame store primitives or references; the actual objects live on the shared Heap.
- **`java` launcher syntax:** Pass a class name without `.class` (`java Name`), or pass `.java` directly (`java Name.java`) for single-file source-code mode.
- **Bytecode ≠ slow:** Interpretation runs first, then JIT compiles hot code paths to native CPU instructions at runtime.

## 4. Quick Recall & Interview Bullets
- WORA works because the JVM decouples the `.class` bytecode format from host CPU/OS hardware.
- JDK includes `javac`, `java`, `jshell`, and `javap`; `.class` files hold bytecode + constant pool + metadata.
- Exceeding stack depth throws `StackOverflowError`; exhausting Heap throws `OutOfMemoryError`.
