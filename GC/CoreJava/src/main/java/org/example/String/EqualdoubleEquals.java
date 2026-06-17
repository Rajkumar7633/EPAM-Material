package org.example.String;

public class EqualdoubleEquals {

     public static void main(String[]args) {
        String s1 = "Hello";
        String s2 = "Hello";
        String s3 = new String("Hello");

         System.out.println(s1 == s2);
         System.out.println(s1 == s3);
         System.out.println(s1.equals(s3));
         String s4 = s3.intern();   // // Returns the pool reference
         System.out.println(s1 == s4); // true -- s4 now points to pool objects
    }
}
