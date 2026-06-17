//  Given a list of words, group them by their length and return a map where the key is the word length and the value is a list of words of that length.

//input : cat dog elephant fox goat ant bat
// output : 3: [cat, dog, fox, ant, bat]
//          4: [goat]
//          8: [elephant]

import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.*;;

public class Goruping {

    public static void main(String[] args){
        Scanner sc = new Scanner(System.in);

        System.out.println("give the list string with sepearte space");


        String input = sc.nextLine();
         Map<Integer, List<String>> grouped = Arrays.stream(input.split("\\s+"))
            .filter(s -> !s.isEmpty())
            .collect(Collectors.groupingBy(String::length));

            System.out.println("Groupped word by length: ");
            grouped.forEach((length, words) -> System.out.println(length+ "("+ words.size()+ ")+"+ words));
    }
}
