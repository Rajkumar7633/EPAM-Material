package MidGCSTREAM.streammmm;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GroupListOfObjectByaSpecificAttribute {

    public static void main(String[] args) {


        class Person {
            String name;
            int age;

            Person(String name, int age) {
                this.name = name;
                this.age = age;
            }

            public int getAge() {
                return age;
            }

            public String getName() {
                return name;
            }
        }

        List<Person> people = List.of(
                new Person("Alice", 25),
                new Person("Raj", 30),
                new Person("Charlie", 25)
        );

        Map<Integer, List<Person>> groupedByAge = people.stream()
                .collect(Collectors.groupingBy(Person::getAge));

        System.out.println("Grouped By Age: "+ groupedByAge);
    }
}
