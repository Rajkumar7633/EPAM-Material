package MidGCSTREAM.Lambda;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Prob1 {

    public static void main(String[] args) {
        List <String> name = Arrays.asList("Charlie", "Raj", "Vansh");


        // Anonymous inner class
//        Collections.sort(name, new Comparator() {
//
//            public int compare(String a, String b){
//                return  a.compareTo(b);
//            }
//        });

        // After java 8
        name.sort((a, b) -> a.compareTo(b));
        name.sort(String::compareTo);
        System.out.println(name);


//        // No Parameters
//
//        Runnable r = new Thread(() ->
//            System.out.println("Hello! "));
//
////        r.run();


        // Sorting With Comparator

        List<String> fruits = Arrays.asList("banana","Apple", "Cherrry");

        fruits.sort((a, b) -> a.compareTo(b));
        System.out.println(fruits);

        // // Filter Sort
        List<Integer> numbers = Arrays.asList(5,2,8,1,9,3);
        numbers.stream()
                .filter(n -> n > 3) // keep number  > 3
                .sorted((a , b) -> a - b) // sort
                .forEach(n -> System.out.print(n + " "));
    }
}
