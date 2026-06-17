package org.example.Dp;

//3. Thread-Safe Singleton (Synchronized)
//📌 Theory
//
//Makes lazy initialization safe in multi-threading
//
//✔ Thread-safe
//❌ Slow (method-level lock)

public class ThreadSafeSingleton {

    private static ThreadSafeSingleton instance;

    private ThreadSafeSingleton() {
    }

    public static synchronized ThreadSafeSingleton getInstance(){
        if(instance==null){
            instance = new ThreadSafeSingleton();
        }
        return  instance;
    }
}


//synchronized → only one thread can enter method
//Ensures only one object is created
//Downside → performance overhead (every call locked)