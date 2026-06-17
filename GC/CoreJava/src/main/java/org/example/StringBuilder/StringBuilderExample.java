package org.example.StringBuilder;

public class StringBuilderExample {

    static void main(String[]args) {
        StringBuilder sb = new StringBuilder("Hello");
        sb.append("Worlds");
        sb.insert(5, ",");
        sb.delete(5,6);
        sb.replace(6,11,"Java");
        sb.reverse();
        sb.deleteCharAt(0);
        System.out.println(sb.length());
        System.out.println(sb.capacity());
        System.out.println(sb.toString());
    }
}
