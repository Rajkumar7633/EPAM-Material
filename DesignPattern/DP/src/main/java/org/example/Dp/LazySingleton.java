package org.example.Dp;


//🧩 2. Lazy Initialization Singleton
//📌 Theory
//
//Object is created only when needed
//
//✔ Saves memory
//❌ Not thread-safe


public class LazySingleton {

    private static LazySingleton instance; // no object yet

    public LazySingleton() {};

    public static LazySingleton getInstance(){
        if(instance==  null){
            instance = new LazySingleton();
        }
        return  instance;
    }
}

//
//instance → initially null
//if (instance == null) → checks if already created
//new LazySingleton() → created only first time
//Problem → multiple threads can create multiple objects ❌