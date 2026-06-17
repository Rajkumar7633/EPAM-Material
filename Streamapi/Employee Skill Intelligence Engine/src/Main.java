import model.Employee;
import model.Skill;
import service.SkillAnalysisService;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        Employee e1 = new Employee("Raj",
                List.of(
                        new Skill("Java", 5),
                        new Skill("Spring", 4)
                ));

        Employee e2 = new Employee("Amit",
                List.of(
                        new Skill("Java", 3),
                        new Skill("React", 2)
                ));

        Employee e3 = new Employee("Neha",
                List.of(
                        new Skill("Java", 1),
                        new Skill("Docker", 4)
                ));

        Employee e4 = new Employee("Krishna",
                List.of(
                        new Skill("Spring", 5),
                        new Skill("Docker", 3)
                ));

        List<Employee> employees = List.of(e1, e2, e3, e4);

        SkillAnalysisService service = new SkillAnalysisService();
        List<String> topSkills = service.findTopSkills(employees);

        System.out.println(topSkills);
    }
}