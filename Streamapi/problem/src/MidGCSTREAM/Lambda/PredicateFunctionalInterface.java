package MidGCSTREAM.Lambda;

import java.security.cert.CertPath;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class PredicateFunctionalInterface {

    public static void main(String[] args) {


        Predicate<String> isLong = s -> s.length() > 5;
        Predicate<Integer> isEven = n -> n % 2 == 0;

        Predicate isLongAndNotBlank = isLong.and(s -> !s.isBlank());
        Predicate isEvenOrNegative = isEven.or(n -> n < 0);

        Predicate isShort = isLong.negate();

        System.out.println(isLong.test("Hello"));
        System.out.println(isLong.test("JavaRocks"));


        System.out.println("This is all Funtion- Transform Input to output------------------------------");

        // Funtion- Transform input to output

        Function<String,Integer> stlen = String::length;
        Function<Integer, String> intToStr = Object::toString;;

        // composition
        Function<String, String> proccess = ((Function<String,String>) String::trim)
                .andThen(String::toUpperCase);// trim thrn uppercase

        Function<String,Integer> strlenAftewrTrim = ((Function<String, String>) String::trim)
                .andThen(String::length); // andThen == compose left-to-left

        Function<Integer, Integer> doubleLeft = x -> x * 2;
        Function<Integer, Integer> addThen = x -> x + 10;
        Function doubleThenAdd = addThen.compose(doubleLeft); //

        System.out.println("DoubleLeft: "+ doubleLeft.apply(5));
        System.out.println("AddThen: "+ addThen.apply(5));
        System.out.println("DoubleThenAdd:  "+ doubleThenAdd.apply(5));

        System.out.println("This is all Consumer --------------------------Accept and process return nothing");

         class User{
            private String email;
            public  User(String email){
                this.email= email;
            }
            public String getEmail(){
                return  email;
            }
        }
        class EmailService{
             void send(String email){
                 System.out.println("Sending email to: "+ email);
             }
        }

        // Dummy Audit Log
        class AuditLog{
             void record(User user){
                 System.out.println("Audit: User processed -> "+ user.getEmail());
             }
        }

        EmailService emailService = new EmailService();
         AuditLog auditLog = new AuditLog();
         List<User> users = Arrays.asList(
                 new User("raj@example.com"),
                 new User("vansh@example.com")
         );

         Map<String, Integer> map = new HashMap<>();
         map.put("Raj", 25);
         map.put("Kumar", 30);
        Consumer<Integer> printer = System.out::println;
        Consumer<User> emailer = user -> emailService.send(user.getEmail());
        // Chaining with andThen

        Consumer<User> auditThenEmail = ((Consumer<User>) u -> auditLog.record(u)).andThen(emailer);

        //Usage in forEach
        users.forEach(auditThenEmail);

        //BiConsumer: accept two arguments
        BiConsumer<String, Integer> printKV = (k , v) ->
                System.out.println(k + " = " + v);
        map.forEach(printKV);


        List<Integer> num = List.of(1,2,3,4,5);

        List<Integer> hel = num.stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.toList(), list -> {
                            Collections.reverse(list);
                            return list;
                        }));
        System.out.println(hel);
    }
}
