import java.util.Arrays;
import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.*;

public class main{
    public static void main(String[]args){
        // String input = "My name is Raj";
    //    String second = List.of(input.split("\\s+")).stream().distinct().sorted(Comparator.comparingInt(String::length).reversed()).skip(1).findFirst().orElse("NO Found");
    // String second = Arrays.stream(input.split("\\s+")).sorted((a,b) -> b.length() - a.length()).skip(1).findFirst().orElse("No found");
    //        System.out.println(second);
    // }

           String s = " The quick brown fox jumps over the lazy dog";

              char ch = s.chars()
               .filter(c -> s.indexOf(c) == s.lastIndexOf(c))
               .mapToObj(c -> (char) c)
               .findFirst()
               .orElse('\0');

               System.out.println(ch);
    } 

}