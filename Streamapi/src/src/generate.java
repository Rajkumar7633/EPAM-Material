import java.util.stream.Stream;

public class generate {

    public static void main(String[] args) {
        String otp = Stream.generate(() -> (int)(Math.random()* 10)).limit(6).map(String::valueOf).reduce("", String::concat);
        System.out.println("OTP: "+otp);
    }
}
