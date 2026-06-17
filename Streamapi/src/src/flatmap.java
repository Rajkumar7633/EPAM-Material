// flatmap vs map

import java.util.List;

public class flatmap {

    public static  void main(String[]args){



    List<List<String>> data = List.of(List.of("A", "B"), List.of("C", "D"));

    // for map
    data.stream().map(list -> list.stream()).forEach(System.out::println);

    System.out.println("-------------------------------------------");

    // flatmap
        data.stream().flatMap(list -> list.stream()).forEach(System.out::println);

    }



}
