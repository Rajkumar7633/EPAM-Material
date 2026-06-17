package org.example.Singleton;


//3. Synchronized Singleton
//Idea
//
//Make method synchronized.
// Internal Working
//Thread-1 enters
//       ↓
//Lock Acquired
//       ↓
//Object Created
//       ↓
//Lock Released
//
//Thread-2 waits

public class SynchronizedSingleton {


    private static SynchronizedSingleton instance;

    public SynchronizedSingleton(){

    }

    public static synchronized SynchronizedSingleton getInstance(){
        if (instance == null){
            instance = new SynchronizedSingleton();
        }
        return  instance;
    }
}

class Main1{
    static void main() {
        SynchronizedSingleton s1 = SynchronizedSingleton.getInstance();
        SynchronizedSingleton s2 = SynchronizedSingleton.getInstance();

        System.out.println(s1 == s2);
    }
}
