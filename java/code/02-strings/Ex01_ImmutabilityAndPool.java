/*
 * Ex01 — Immutability & String Constant Pool (Scratch)
 *
 * Task:
 * Write a complete Java program (class Ex01_ImmutabilityAndPool with a main method) that demonstrates:
 * 1. String immutability: create a String s1 = "  espresso  ", call s1.trim() WITHOUT reassigning it,
 *    and print s1; then assign the result to s2 = s1.trim() and print s2 to show the original was unchanged.
 * 2. String Constant Pool vs heap allocation:
 *    - Create two string literals a = "java" and b = "java".
 *    - Create a heap string c = new String("java").
 *    - Create d = c.intern().
 *    - Print the boolean results of (a == b), (a == c), and (a == d) with clear labels.
 *
 * Expected behavior:
 * Compiling and running with javac/java prints:
 * - Unchanged s1 ("  espresso  ") and trimmed s2 ("espresso")
 * - a == b -> true, a == c -> false, a == d -> true
 */
