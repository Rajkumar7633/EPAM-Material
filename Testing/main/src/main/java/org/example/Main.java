package org.example;
public class Main {


        public int  helper(int a,int b) {

            return Math.addExact(a , b);
        }

        public static void main(String[] args) {
            Main obj = new Main();

            int result = obj.helper(5 , 10);
            System.out.println(result);
        }



    }