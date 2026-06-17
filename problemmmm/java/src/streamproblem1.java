//. Anagram Grouping
//Problem:
//Given a list of words, group them into lists of anagrams. Return a list of lists,
// where each inner list contains words that are anagrams of each other.
// input : listen silent enlist inlets google giggle
// output :Anagram groups:
//[listen, silent, enlist, inlets]
//[google]
//[giggle]

import java.util.*;
import java.util.stream.Collectors;

public class streamproblem1 {

    public static  void main(String[]args){
        Scanner sc = new Scanner(System.in);
        System.out.println("Write the string with using space ");

        String input = sc.nextLine();
        List<String> list = Arrays.stream(input.split("\\s+")).filter(s -> !s.isEmpty()).collect(Collectors.toList());

        Map<String, List<String>> grouped = list.stream().collect(Collectors.groupingBy(word -> {
            char[] chars = word.toCharArray();
            Arrays.sort(chars);
            return new String(chars);

        }));
        System.out.println("Anangram Group");
        grouped.values().forEach(System.out::println);


    }
}
