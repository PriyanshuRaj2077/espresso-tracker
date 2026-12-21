/*
 * Ex01 — Why Java & Write Once, Run Anywhere (Scratch)
 *
 * Task:
 * Write a complete Java program (class Ex01_PlatformProbe with a main method) that inspects
 * the live JVM environment executing your bytecode:
 * 1. Query System.getProperty(...) for:
 *    - "java.version"
 *    - "java.vm.name"
 *    - "os.name"
 *    - "os.arch"
 * 2. Print each property clearly labeled, plus print the command-line arguments passed to main(String[] args)
 *    (or "none" if args.length == 0).
 *
 * Expected behavior:
 * Compiling with `javac Ex01_PlatformProbe.java` produces `Ex01_PlatformProbe.class` (portable bytecode),
 * and running `java Ex01_PlatformProbe` prints the active JDK version, JVM engine name, host OS, and CPU architecture.
 * (Hint: make sure the filename or public class name matches — rename either your class to match the file
 * or test what `javac` enforces!)
 */
