package org.example.String;

public class StringImmutable {

    static void main(String[]args) {
        String orginal = "Hello";
        String upper = orginal.toUpperCase(); // New Object 'HELLO'
        String replaced = orginal.replace('l','r'); // New Object 'Herro'
        System.out.println(orginal);  //Still 'Hello' -- never changed
        System.out.println(upper); // 'HELLO' (new object)
        System.out.println(replaced); // 'Herro' (new Object)

    }
}
