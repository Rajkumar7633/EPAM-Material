package org.example.Singleton;

//Idea
//
//Create object only when required.
public class LazySingleton {


    private static LazySingleton instance;

    private LazySingleton(){
        System.out.println("Object Created");
    }

    public static LazySingleton getInstance() {
        if (instance == null) {
            instance = new LazySingleton();
        }
        return instance;
    }

}

class main{
    static void main(String[]args) {
        LazySingleton l1 =  LazySingleton.getInstance();
        LazySingleton l2 = LazySingleton.getInstance();

        System.out.println(l1== l2);

    }
}
