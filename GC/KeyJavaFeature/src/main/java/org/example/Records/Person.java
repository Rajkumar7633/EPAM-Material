package org.example.Records;

public record Person(String name, int age) {
}

class Main{
    static void main() {
        Person person = new Person("Raj", 123);
        System.out.println(person);
        System.out.println(person.name());
        System.out.println(person.age());
    }
}

