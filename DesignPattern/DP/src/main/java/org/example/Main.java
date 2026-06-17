package org.example;

import org.example.Dp.*;

public class Main {
    public static void main(String[] args) {


        // Eager
        EagerSingleton e1 = EagerSingleton.getInstance();
        EagerSingleton e2 = EagerSingleton.getInstance();
        System.out.println(e1 == e2);

        // Lazy
        LazySingleton l1 = LazySingleton.getInstance();
        LazySingleton l2 = LazySingleton.getInstance();
        System.out.println(l1 == l2);

        //Thread-safe
        ThreadSafeSingleton t1 = ThreadSafeSingleton.getInstance();
        ThreadSafeSingleton t2 = ThreadSafeSingleton.getInstance();
        System.out.println(t1 == t2);

        // Double Checked
        DoubleCheckedLocking d1 = DoubleCheckedLocking.getInstance();
        DoubleCheckedLocking d2 = DoubleCheckedLocking.getInstance();
        System.out.println(d1 == d2);

        // Bill Pugh
        BullPughSingleton b1 = BullPughSingleton.getInstance();
        BullPughSingleton b2 = BullPughSingleton.getInstance();
        System.out.println(b1 == b2);

        //Enum
        EnumSingleton e = EnumSingleton.INSTANCE;
        e.show();
    }
}
