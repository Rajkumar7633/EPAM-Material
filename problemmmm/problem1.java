import java.lang.reflect.Array;
import java.util.Arrays;

public class problem1 {
    public static void main(String[] args){

    
    String st = "swiss";
    String remo = Arrays.stream(st.split("\\s+")).distinct().findFirst().orElse("No Found");

    System.out.println(remo);
    }
}
