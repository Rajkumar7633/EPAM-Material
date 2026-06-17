package Interview;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class PB7 {

    public static void main(String[] args) {
//        String str= "swiss";
//       int freq[] = new int[256];
//       for(char c: str.toCharArray()){
//           freq[c]++;
//       }
//       for(char c : str.toCharArray()){
//           if(freq[c]==1){
//               System.out.println(c);
//               break;
//           }
//       }

        String s = "swtss";

//        char ch = s.chars()
//                .filter(c -> s.indexOf(c) == s.lastIndexOf(c))
//                .mapToObj(c -> (char) c)
//                .findFirst()
//                .orElse(null);
        Character ch = s.chars()
                        .mapToObj(c -> (char)c)
                                .collect(Collectors.groupingBy(c -> c, LinkedHashMap::new, Collectors.counting()))
                                        .entrySet()
                                                .stream()
                                                        .filter(e -> e.getValue()==1)
                                                                .map(Map.Entry::getKey)
                                                                        .findFirst()
                                                                                .orElse(null);


        System.out.println(ch);
    }
}
