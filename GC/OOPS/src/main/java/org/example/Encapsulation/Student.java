package org.example.Encapsulation;

//The Three Rules of Encapsulation
//• Make all fields private: No class can directly access your data.
//• Provide public getters: Controlled read access.
//• Provide public setters with validation: Controlled, validated write access.

public class Student {

    // RULE 1 :  All field are private
    private  String name;
    private  int age;
    private double gpa;

    public Student(String name, int age, double gpa){
        this.name = name;
        setAge(age); // use setter for validation event in constructor
        setGpa(gpa);
    }

    // RULE 2: Public Getters - read only access
    public String getName(){
        return  name;
    }

    public int getAge() {
        return age;
    }

    public double getGpa() {
        return gpa;
    }

    // Rule 3 :  Public SETTER with Validation
    public void setName(String name){
        if(name == null || name.isBlank()){
            throw new IllegalArgumentException("Name cannot be empty!");
        }
        this.name= name;
    }

    public void setAge(int age) {
        if(age < 1 || age > 150){
            throw new IllegalArgumentException("Age must be 1-150. got: "+ age);
        }
        this.age = age;
    }

    public void setGpa(double gpa){
        if(gpa< 0.0 || gpa > 10.0){
            throw new IllegalArgumentException("GPA must be 0.0-10.0, got: "+ gpa);
        }
        this.gpa = gpa;
    }

    @Override
    public String toString(){
        return String.format("Student[%s, age=%d, GPA=%.1f]", name, age,gpa);
    }
}

class Main{
    static void main(String[]ags) {
        Student s = new Student("Alice", 20, 8.5);
        System.out.println(s);

        /// s.age = -5;    // COMPILE ERROR — private field!
        //        // s.gpa = 999;   // COMPILE ERROR — private field!
                s.setAge(21);     // OK
        //        // s.setGpa(15.0);// RuntimeException: GPA must be 0.0-10.0
        //        System.out.println(s.getGpa());  // 8.5
    }
}