package Esential;

import java.util.Comparator;
import java.util.Scanner;

public class pr1 {


    public int  helper(int a,int b) {

        return a + b;
    }

    public static void main(String[] args) {
        pr1 obj = new pr1();

        int result = obj.helper(5 , 10);
        System.out.println(result);
    }
}
