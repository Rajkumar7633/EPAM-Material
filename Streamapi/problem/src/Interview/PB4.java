package Interview;

import java.util.Arrays;

//🧩 PROBLEM
//Input  : "I love programming in Java language"
//Output : programming (longest), Java (second longest) → Answer: Java

public class PB4 {

    public static void main(String[] args) {
        String str = "I love programming in Java language";
        String result = Arrays.stream(str.split(" "))
                        .distinct()
                                .sorted((a, b) -> b.length() - a.length())
                                        .skip(1)
                                                .findFirst().orElse("");

        System.out.println("Second Largest Word: "+ result);
    }
}
