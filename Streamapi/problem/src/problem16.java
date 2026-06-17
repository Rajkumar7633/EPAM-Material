

//Q16) Given a list of strings, find the first string starting with the letter 'A'.
import java.util.*;
public class problem16 {

    public static void main(String[] args) {
        List<String> list= Arrays.asList("raj", "vansh", "kamal","Anarkali", "Apurva");

       Optional<String> st = list.stream().filter(s -> s.startsWith("A")).findFirst();

       if(st.isPresent()){
           System.out.println(st.get());
       }
       else{
        System.out.println("Not found");}
    }
}
