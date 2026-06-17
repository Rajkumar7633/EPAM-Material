package model;

import java.util.List;

public class Employee {

    private  final String name;
    private final List<Skill> skills;

    public  Employee(String name, List<Skill> skills){
        this.name = name;
        this.skills = skills;
    }

    public String getName() {
        return name;
    }

    public List<Skill> getSkills() {
        return skills;
    }
}
