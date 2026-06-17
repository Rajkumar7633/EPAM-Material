// Identify to k performers based on scores (descending)

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class Codility2 {


    public List<String> topKStudent(List<StudentScore> studenScores, int k){
        if(studenScores ==  null || k <=0){
            return new ArrayList<>();
        }
        // this is for first approch

//        return studenScores.stream().sorted((x1, x2)-> {
//            if(x1.score != x2.score) return Integer.compare(x2.score, x1.score);
//            return x1.name.compareTo(x2.name);
//        })

        // This is 2nd method
        return studenScores.stream()
                .sorted(Comparator.comparingInt((StudentScore s) -> s.score)
                        .reversed()
                        .thenComparing(s -> s.name))
                .limit(k)
                .map(s -> s.name)
                .collect(Collectors.toList());
    }
    public static void main(String[] args) {

        Codility2 sol = new Codility2();


        List<StudentScore> list = new ArrayList<>();
        list.add(new StudentScore(1, "Raj",88));
        list.add(new StudentScore(2, "Vansh", 98));
        list.add(new StudentScore(3, "Krishna", 100));

        int k = 2;
        List<String> result = sol.topKStudent(list, k);
        System.out.println("Top "+ k + "Students: " + result);
    }
}

class StudentScore{
    int id;
    String name;
    int score;

    StudentScore(int id, String name, int score){
        this.id = id;
        this.name = name;
        this.score = score;

    }
}
