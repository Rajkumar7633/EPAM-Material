🧩 PROBLEM 2 — Log Analyzer (Production-Level) 🔥
🧠 Concept Mix

iterate • limit • skip • filter • peek • map • reduce

📘 Problem Statement

You receive system logs as a stream of strings.

Each log format:

LEVEL:MESSAGE


Example:

ERROR:DB_FAILED
INFO:STARTED
WARN:MEMORY


Tasks:

Ignore first 3 logs (warm-up)

Process next 10 logs

Count total ERROR logs

Return the longest ERROR message

🎯 Expected Output
class Result {
long errorCount;
Optional<String> longestErrorMessage;
}