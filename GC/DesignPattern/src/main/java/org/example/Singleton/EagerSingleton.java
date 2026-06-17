package org.example.Singleton;

// Object is created immediately when class loads.
//
//When to Use
//
//✅ Small objects
//
//✅ Object always needed
//
//        Problem
//Object created even if never used.

public class EagerSingleton {

    private static final EagerSingleton INSTANCE = new EagerSingleton();

    private EagerSingleton(){
        System.out.println("Object Created");
    }

    public static EagerSingleton getInstance(){
        return INSTANCE;
    }

    public void show(){
        System.out.println("Eage Singleton");
    }

}
class Main{
    public static void main(String[]args) {
        EagerSingleton e1 = EagerSingleton.getInstance();
        EagerSingleton e2 = EagerSingleton.getInstance();
        System.out.println(e1 == e2);
        e1.show();
    }
}


