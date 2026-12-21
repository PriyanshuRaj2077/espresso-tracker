# Java Strings (`java.lang.String` & `java.lang.StringBuilder`)

Official References:
- https://dev.java/learn/numbers-strings/strings/
- https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/String.html
- https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/StringBuilder.html

## 1. First Principles (Why This Exists & Core Mechanism)

- **The Problem:** Raw null-terminated character arrays (`char*` in C) force manual memory allocation, manual bounds checking, and risk buffer overflows or accidental mutation of shared text across threads, APIs, and security boundaries (e.g., file paths, URLs, credentials).
- **The Core Mechanism:**
  - `java.lang.String` is an **immutable** object representing a sequence of UTF-16 `char` code units. Once constructed, its contents cannot change; any "modifying" method (`toUpperCase()`, `replace()`, `substring()`) allocates and returns a new `String`.
  - Because `String` values cannot change, the JVM safely deduplicates string literals (and `.intern()`ed strings) in the **String Constant Pool** so identical literals share a single canonical instance.
  - Because immutability makes repeated `+` concatenation inside loops create quadratic temporary objects, Java pairs `String` with **`StringBuilder`**, a mutable character sequence for in-place assembly before producing a final `String`.

## 2. Official Specification & Key APIs

- **Creation & Pooling:**
  - String literal (`String s = "hello";`) resolves to the String Constant Pool.
  - Constructor (`new String("hello")`) explicitly allocates a distinct heap `String` instance; `.intern()` looks up or adds the canonical pooled reference.
- **Encoding & Indexing:**
  - Represents text in **UTF-16** format (supplementary characters use surrogate pairs). Indices in `length()`, `charAt(int)`, and `substring(...)` operate on UTF-16 `char` code units.
- **Equality:**
  - `==` checks reference identity (same object address).
  - `String.equals(Object)` and `equalsIgnoreCase(String)` compare character contents.
- **Inspection, Extraction, Splitting & Joining:**
  - `length()`, `charAt(int index)`, `indexOf(String str)`, `contains(CharSequence s)`
  - `substring(int beginIndex)` / `substring(int beginIndex, int endIndex)`
  - `toLowerCase()`, `toUpperCase()`, `trim()`, `strip()`, `isBlank()`
  - `split(String regex)`, `String.join(CharSequence delimiter, CharSequence... elements)`
- **Mutable Assembly (`StringBuilder`):**
  - Mutable character sequence for building strings efficiently across loops (`append(...)`, `insert(...)`, `toString()`).
- **Formatting & Text Blocks:**
  - `String.format(...)` and instance `.formatted(...)` with format specifiers (`%s`, `%d`, etc.).
  - Text blocks (`""" ... """`) for multi-line literals with automatic stripping of incidental leading indentation.
- **Null Safety:**
  - Per the `java.lang.String` API specification, passing `null` to a `String` constructor or method throws `NullPointerException` unless explicitly documented otherwise.

## 3. Edge Cases & Common Pitfalls

- **Comparing Strings with `==` instead of `.equals()`:** `==` only appears to work for pooled literals; dynamically constructed strings (`new String(...)`, `StringBuilder.toString()`, runtime concatenation) have distinct references and fail `==` even when characters match.
- **`StringBuilder.equals()` Trap:** `StringBuilder` implements `Comparable` but **does not override `Object.equals(Object)`**. Calling `sb1.equals(sb2)` compares object references (just like `==`), not contents—convert with `.toString().equals(...)` first.
- **Ignoring Return Values on Immutable `String`:** Calling `s.trim()` or `s.toUpperCase()` without assigning the return value discards the new string and leaves `s` unchanged.
- **Loop Concatenation with `+`:** Concatenating inside loops creates repeated intermediate `String` allocations; use `StringBuilder` for iterative string building.
- **`charAt()` vs Supplementary Unicode Characters:** Indexing operates on UTF-16 `char` code units, so characters outside the Basic Multilingual Plane (like many emoji) occupy two `char` positions (a surrogate pair).
