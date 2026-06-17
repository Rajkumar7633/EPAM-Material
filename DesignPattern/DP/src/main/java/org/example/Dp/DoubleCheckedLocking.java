package org.example.Dp;

//
//4. Double-Checked Locking Singleton
//📌 Theory
//
//Reduces synchronization cost by checking twice
//
//✔ Thread-safe
//✔ Better performance
//✔ Most used

public class DoubleCheckedLocking {

    private static volatile DoubleCheckedLocking instance;

    private DoubleCheckedLocking() {}

    public static DoubleCheckedLocking getInstance(){

        if(instance == null) {  // First check (no lock)


            synchronized (DoubleCheckedLocking.class) {


                if (instance == null) {// Second check (with lock)
                    instance = new DoubleCheckedLocking();

                }
            }
        }
        return instance;
    }
}


//volatile → prevents memory inconsistency
//First if → avoids locking every time
//synchronized → ensures only one thread creates object
//Second if → double safety check