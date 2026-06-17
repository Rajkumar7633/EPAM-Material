# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run

Maven project under `DP/`. All commands run from the `DP/` directory.

```bash
# Compile
mvn compile

# Run Main class
mvn exec:java -Dexec.mainClass="org.example.Main"

# Package
mvn package
```

Java version: **25** (configured in `pom.xml`).

## Project Structure

- `DP/src/main/java/org/example/` — main source root
  - `Main.java` — entry point
  - `Dp/` — design pattern implementations

## Architecture

This is a **Java learning project** focused on design pattern implementations. Each pattern variant lives in its own class under `org.example.Dp`.

Currently implemented: **Singleton pattern** in 5 variants:

| Class | Strategy | Thread-safe | Notes |
|---|---|---|---|
| `EagerSingleton` | Eager init at class load | Yes (JVM) | Simple but always allocates |
| `LazySingleton` | Lazy init on first call | No | Not safe for multithreading |
| `ThreadSafeSingleton` | Synchronized method | Yes | Performance overhead on every call |
| `DoubleCheckedLocking` | Volatile + double-check | Yes | Best general-purpose approach |
| `BullPughSingleton` | Bill Pugh / inner static class | Yes | Clean, no sync overhead |

When adding new design pattern families (Factory, Observer, etc.), follow the same convention: create a new sub-package under `org.example.Dp` (e.g., `org.example.Dp.Factory`) and add one class per variant.
