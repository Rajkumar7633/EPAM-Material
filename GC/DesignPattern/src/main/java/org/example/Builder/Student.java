package org.example.Builder;

public class Student {

    private String name;
    private int age;
    private String email;
    private String city;


    private Student(StudentBuilder builder){
        this.name = builder.name;
        this.age = builder.age;
        this.email = builder.email;
        this.city = builder.city;
    }
    public void display(){
        System.out.println(name);
        System.out.println(age);
        System.out.println(email);
        System.out.println(city);
    }
    public static class StudentBuilder{
        private String name;
        private int age;
        private String email;
        private String city;

        public StudentBuilder setName(String name){
            this.name = name;
            return this;
        }

        public StudentBuilder setAge(int age){
            this.age = age;
            return this;
        }

        public StudentBuilder setEmail(String email){
            this.email = email;
            return this;
        }
        public StudentBuilder setCity(String city){
            this.city = city;
            return this;
        }
        public Student build(){
            return new Student(this);
        }
    }
}

class Main{
    static void main(String[]args) {
        Student student = new Student.StudentBuilder()
                .setName("Raj")
                .setAge(22)
                .setEmail("raj@gmail.com")
                .setCity("Delhi")
                .build();

        student.display();
    }
}