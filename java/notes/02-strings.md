# Notes — Java Strings (`java.lang.String` & `java.lang.StringBuilder`)

- **Related Spec:** [docs/02-strings.md](../docs/02-strings.md)
- **Last Updated:** 2026-12-21

## 1. Mental Model (In Plain Words)
- **Core problem:** Raw mutable `char*` arrays risk buffer overflows and accidental mutation across threads, APIs, and security boundaries.
- **How it works:**
  - `String` is an immutable UTF-16 sequence—any "edit" returns a new `String`.
  - Because `String` never changes, identical literals safely share one instance in the String Constant Pool.
  - `StringBuilder` provides a mutable buffer so loop concatenation avoids quadratic temporary `String` allocations.

## 2. Problems Solved Log

_No scored checks logged yet — entries will be appended automatically after each `check`._

## 3. Trade-Offs & Pitfalls to Remember
- **`==` vs. `.equals()`:** `==` checks reference identity (breaks on `new String(...)`, `StringBuilder.toString()`, or runtime concatenation); `.equals()` compares characters.
- **`StringBuilder.equals()` trap:** Does not override `Object.equals()`—convert with `.toString().equals(...)` first.
- **Ignored return values:** Calling `s.trim()` or `s.toUpperCase()` without reassigning discards the new string.
- **UTF-16 indexing:** `charAt()`/`length()` count `char` code units, so supplementary Unicode characters (e.g., many emoji) take 2 positions.

## 4. Quick Recall & Interview Bullets
- String literals resolve to the String Constant Pool; `new String(...)` forces a distinct heap allocation (`.intern()` returns the canonical pooled reference).
- Use `StringBuilder` instead of `+` inside loops.
- Most `String` methods throw `NullPointerException` on `null` unless documented otherwise.
