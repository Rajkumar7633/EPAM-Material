package org.example.Dp;

//📌 Theory
//
//Uses static inner class for lazy loading
//
//✔ Thread-safe
//✔ No synchronization
//✔ Clean & efficient

public class BullPughSingleton {
    private BullPughSingleton() {}

    // Inner static class (Loaded only when needed)
    private static class Helper{
        private  static final BullPughSingleton INSTANCE = new BullPughSingleton();

    }

    public static BullPughSingleton getInstance(){
        return Helper.INSTANCE;
    }
}
