package service;

import model.Employee;
import model.Skill;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static java.util.Map.Entry.comparingByValue;

public class SkillAnalysisService {

    public List<String> findTopSkills(List<Employee> employees){

//        Ignore employees with ANY skill experience < 2 years
        return employees.stream().filter(emp -> emp.getSkills().stream().noneMatch(skill -> skill.getExperience() < 2)
        )

        // 2️⃣ Flatten skills across valid employees
                .flatMap(emp -> emp.getSkills().stream())

        // 3️⃣ Group by skill name → total experience
                .collect(Collectors.groupingBy(Skill::getName, Collectors.summingInt(Skill::getExperience)
                ))

        // 4️⃣ Convert map to stream & sort by total experience DESC

                .entrySet().stream().sorted(Map.Entry.<String,Integer>comparingByValue().reversed())

         //Take top 3
                .limit(3)
                //Extract skill name
                .map(Map.Entry::getKey).toList();
    }
}
