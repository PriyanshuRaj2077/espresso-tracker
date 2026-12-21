# First Principles and Origin of Java

Official References:
- https://dev.java/learn/getting-started/
- https://docs.oracle.com/javase/specs/jvms/se25/html/jvms-1.html
- https://docs.oracle.com/javase/specs/jvms/se25/html/jvms-2.html

## 1. First Principles (Why This Exists & Core Mechanism)

- **The Problem:** Traditional native-compiled languages (like C and C++) compile source code directly into CPU- and OS-specific machine code. A binary compiled for one CPU architecture or operating system will not run on another without recompiling and porting platform-specific memory/OS assumptions. Manual `malloc`/`free` memory management also makes dangling pointers, buffer overflows, and memory leaks pervasive.
- **The Core Mechanism ("Write Once, Run Anywhere"):**
  - Instead of compiling `.java` source straight to host CPU machine code, `javac` compiles source into **platform-independent bytecode** stored in `.class` files.
  - Bytecode is the instruction set of an **abstract computing machine**—the **Java Virtual Machine (JVM)**. Any OS/CPU with a compliant JVM implementation can load, verify, and execute the same `.class` binary.
  - At runtime, the JVM avoids pure slow interpretation by combining an **Interpreter** with a **Just-In-Time (JIT) compiler** that detects hot code paths and compiles them into native host CPU instructions, while an automatic **Garbage Collector** manages heap allocation/deallocation.

## 2. Official Specification & Key APIs

- **JDK vs. Bytecode vs. JVM:**
  - **JDK (Java Development Kit):** Developer toolkit containing `javac` (compiler), `java` (launcher), `jshell` (REPL), `javap` (class file disassembler), and standard class libraries.
  - **Class File Format (`.class`):** Hardware- and OS-independent binary stream of 8-bit bytes (multi-byte items in big-endian order) containing bytecode opcodes, a constant pool, symbol table, fields, and methods.
  - **JVM (Java Virtual Machine):** Abstract machine decoupled from the Java source language itself—it knows only the `.class` format.
- **Compilation & Execution Pipeline:**
  1. Write source in `Name.java` (matching the `public class Name` and entry point `public static void main(String[] args)`).
  2. Compile: `javac Name.java` -> produces `Name.class`.
  3. Execute: `java Name` -> JVM Class Loader loads & verifies bytecode, then executes via Interpreter + JIT.
  4. **Shortcut Workflows:** `java Name.java` (single-file source-code launcher, JEP 330; expanded to multi-file in JDK 22+) compiles in memory without emitting `.class` files; `jshell` provides an interactive REPL.
- **JVM Run-Time Data Areas (JVMS Chapter 2.5):**
  - **Per-Thread:**
    - `pc` Register: address of current JVM instruction (undefined if `native`).
    - JVM Stack: stores **Frames** (local variables, operand stack/partial results, method invocation/return). Throws `StackOverflowError` if depth limit exceeded.
    - Native Method Stack: supports `native` (C/C++) calls.
  - **Shared Across All Threads:**
    - **Heap:** runtime data area for all class instances (objects) and arrays; managed by the Garbage Collector; throws `OutOfMemoryError` when exhausted.
    - **Method Area:** stores per-class structures (field/method metadata, bytecode, run-time constant pool).
    - **Run-Time Constant Pool:** per-class/interface runtime representation of the `.class` `constant_pool` table (numeric/string literals and symbolic references).

## 3. Edge Cases & Common Pitfalls

- **Passing `.class` or `.java` inconsistently to `java`:** `java HelloWorld` expects a compiled class name on the classpath (no `.class` extension), whereas `java HelloWorld.java` triggers source-code mode. Running `java HelloWorld.class` fails with `Could not find or load main class`.
- **Class Name vs. Filename Mismatch:** A `public` top-level class `Foo` must live in `Foo.java`, or `javac` rejects compilation.
- **Stack vs. Heap Misconception:** Objects themselves live on the shared **Heap**; local variables inside a method frame only hold primitives or **references** pointing to objects on the Heap.
- **Assuming Bytecode Is "Slow Interpreted Code":** While bytecode starts interpreted, the JIT compiler compiles hot methods to native machine code at runtime.
