package model;

public class Skill {

    private final  String name;
    private final int experience;

    public Skill(String name, int experience){
        this.experience = experience;
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public int getExperience() {
        return experience;
    }
}
