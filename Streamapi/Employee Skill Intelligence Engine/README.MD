🧩 PROBLEM 3 — Employee Skill Intelligence Engine (VERY HARD 😈)
🧠 Concept Mix

flatMap • mapToInt • groupingBy • reduce • sorted • limit • Optional

📘 Problem Statement

Each employee has multiple skills with experience (years).

class Skill {
String name;
int experience;
}

class Employee {
String name;
List<Skill> skills;
}

🎯 Tasks

Ignore employees with ANY skill experience < 2 years

Find top 3 most common skills

For each of those skills, calculate total experience

Sort skills by total experience (DESC)

🧠 Expected Output
List<String> topSkills;

⚠️ Confusion Points

Filtering based on nested condition

Flattening skills

Grouping + reducing

Sorting complex results