package org.example.Dp;


//1. Eager Initialization Singleton
//📌 Theory
//
//Object is created at class loading time
//
//✔ Thread-safe (JVM handles it)
//❌ Memory waste if not used

public class EagerSingleton {

    private static final EagerSingleton instance = new EagerSingleton();

    //Step2: Private Constructor (no external Object creation)
    private EagerSingleton() {}

    // Step3 : Global Access Point

    public static EagerSingleton getInstance(){
        return  instance;
    }
}


//private static final → only one instance, cannot change
//new EagerSingleton() → created immediately
//private constructor → prevents new keyword usage outside
//getInstance() → returns same object always

