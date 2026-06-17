package Interview;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

//["Hello", "abc", "1wood", "23bottle"]
//[1wood, 23bottle]
public class PB1 {
    public static void main(String[] args) {
        List<String> list = Arrays.asList("Hello", "abc", "1wood", "23bottle");

        // Data Structure
//        List<String> result = new ArrayList<>();
//
//        for(String str: list){
//            if(!str.isEmpty()&& Character.isDigit(str.charAt(0))) result.add(str);
//        }
//        System.out.println(result);

        List<String> result = list.stream()
                .filter(s -> !s.isEmpty() && Character.isDigit(s.charAt(0))).collect(Collectors.toList());

        System.out.println(result);
    }
}
