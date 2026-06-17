package MidGCSTREAM.streammmm;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class MostFrquentElement {


    public static void main(String[] args) {
        List<String> words = List.of("applee","banana","applee","orange","banana", "applee");

        String mostFre = words.stream()
                .collect(Collectors.groupingBy(s -> s,Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);

        System.out.println("Most Frequent: "+ mostFre);



    }
}
